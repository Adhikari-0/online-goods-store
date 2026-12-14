package com.store.inventory.service.impl;

import com.store.catalog.entity.ProductVariant;
import com.store.catalog.repository.ProductVariantRepository;
import com.store.common.exception.BusinessException;
import com.store.common.exception.ResourceNotFoundException;
import com.store.inventory.dto.*;
import com.store.inventory.entity.*;
import com.store.inventory.enums.StockMovementTypeEnum;
import com.store.inventory.repository.*;
import com.store.inventory.service.InventoryService;
import com.store.inventory.service.StockAlertService;
import com.store.security.CustomUserDetails;
import com.store.user.User;
import com.store.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryServiceImpl implements InventoryService {

	private final InventoryRepository inventoryRepository;
	private final WarehouseRepository warehouseRepository;
	private final ProductVariantRepository variantRepository;
	private final ReservationRepository reservationRepository;
	private final StockMovementRepository movementRepository;
	private final StockAlertService stockAlertService;
	private final UserRepository userRepository;

	@Override
	public InventoryResponse create(CreateInventoryRequest req) {
		if (inventoryRepository.findByVariantIdAndWarehouseId(req.getVariantId(), req.getWarehouseId()).isPresent()) {
			throw new BusinessException("Inventory row already exists for this variant/warehouse");
		}
		ProductVariant variant = variantRepository.findById(req.getVariantId())
				.orElseThrow(() -> new ResourceNotFoundException("Variant not found"));
		Warehouse wh = warehouseRepository.findById(req.getWarehouseId())
				.orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));

		Inventory inv = Inventory.builder().variant(variant).warehouse(wh)
				.quantity(req.getQuantity() != null ? req.getQuantity() : 0).reserved(0)
				.reorderPoint(req.getReorderPoint() != null ? req.getReorderPoint() : 5).build();
		Inventory saved = inventoryRepository.save(inv);
		stockAlertService.checkAndCreate(saved);
		return toResponse(saved);
	}

	@Override
	public InventoryResponse get(Long id) {
		return toResponse(find(id));
	}

	@Override
	public List<InventoryResponse> listByVariant(Long variantId) {
		return inventoryRepository.findAllByVariantId(variantId).stream().map(this::toResponse).toList();
	}

	@Override
	public List<StockMovementResponse> movements(Long inventoryId) {
		find(inventoryId);
		return movementRepository.findAllByInventoryIdOrderByCreatedAtDesc(inventoryId).stream()
				.map(this::toMovementResponse).toList();
	}

	@Override
	public InventoryResponse adjust(AdjustStockRequest req) {
		Inventory inv = find(req.getInventoryId());
		int newQty = inv.getQuantity() + req.getDelta();
		if (newQty < 0)
			throw new BusinessException("Adjustment would produce negative stock");
		if (inv.getReserved() > newQty)
			throw new BusinessException("Cannot adjust below reserved amount");

		inv.setQuantity(newQty);
		inventoryRepository.save(inv);
		recordMovement(inv, StockMovementTypeEnum.ADJUSTMENT, req.getDelta(), null, req.getReason());
		stockAlertService.checkAndCreate(inv);
		return toResponse(inv);
	}

	@Override
	public Long reserve(ReserveStockRequest req) {
		Inventory inv = inventoryRepository.findByVariantIdAndWarehouseId(req.getVariantId(), req.getWarehouseId())
				.orElseThrow(() -> new ResourceNotFoundException("Inventory row not found"));

		if (inv.available() < req.getQuantity()) {
			throw new BusinessException("Insufficient stock. Available: " + inv.available());
		}

		inv.setReserved(inv.getReserved() + req.getQuantity());
		inventoryRepository.save(inv);

		Reservation res = reservationRepository.save(
				Reservation.builder().inventory(inv).orderId(req.getOrderId()).quantity(req.getQuantity()).build());

		recordMovement(inv, StockMovementTypeEnum.RESERVE, -req.getQuantity(), "ORDER-" + req.getOrderId(), null);
		stockAlertService.checkAndCreate(inv);
		return res.getId();
	}

	@Override
	public void release(ReleaseStockRequest req) {
		Reservation res = reservationRepository.findById(req.getReservationId())
				.orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

		if (Boolean.TRUE.equals(res.getReleased()) || Boolean.TRUE.equals(res.getCommitted())) {
			return;
		}

		Inventory inv = res.getInventory();
		inv.setReserved(inv.getReserved() - res.getQuantity());
		inventoryRepository.save(inv);

		res.setReleased(true);
		res.setClosedAt(Instant.now());
		reservationRepository.save(res);

		recordMovement(inv, StockMovementTypeEnum.RELEASE, res.getQuantity(), "ORDER-" + res.getOrderId(), null);
		stockAlertService.checkAndCreate(inv);
	}

	@Override
	public void commit(CommitStockRequest req) {
		Reservation res = reservationRepository.findById(req.getReservationId())
				.orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

		if (Boolean.TRUE.equals(res.getCommitted()))
			return;
		if (Boolean.TRUE.equals(res.getReleased()))
			throw new BusinessException("Reservation already released");

		Inventory inv = res.getInventory();
		inv.setQuantity(inv.getQuantity() - res.getQuantity());
		inv.setReserved(inv.getReserved() - res.getQuantity());
		inventoryRepository.save(inv);

		res.setCommitted(true);
		res.setClosedAt(Instant.now());
		reservationRepository.save(res);

		recordMovement(inv, StockMovementTypeEnum.COMMIT, -res.getQuantity(), "ORDER-" + res.getOrderId(), null);
		stockAlertService.checkAndCreate(inv);
	}

	@Override
	public InventoryResponse receive(ReceiveStockRequest req) {
		Inventory inv = inventoryRepository.findByVariantIdAndWarehouseId(req.getVariantId(), req.getWarehouseId())
				.orElseGet(() -> {
					ProductVariant variant = variantRepository.findById(req.getVariantId())
							.orElseThrow(() -> new ResourceNotFoundException("Variant not found"));
					Warehouse wh = warehouseRepository.findById(req.getWarehouseId())
							.orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
					return inventoryRepository.save(Inventory.builder().variant(variant).warehouse(wh).quantity(0)
							.reserved(0).reorderPoint(5).build());
				});

		inv.setQuantity(inv.getQuantity() + req.getQuantity());
		inventoryRepository.save(inv);

		recordMovement(inv, StockMovementTypeEnum.INBOUND, req.getQuantity(), req.getPurchaseOrderRef(), null);
		stockAlertService.checkAndCreate(inv);
		return toResponse(inv);
	}

	private Inventory find(Long id) {
		return inventoryRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Inventory not found: " + id));
	}

	private void recordMovement(Inventory inv, StockMovementTypeEnum type, Integer delta, String reference,
			String note) {
		movementRepository.save(StockMovement.builder().inventory(inv).type(type).quantityChange(delta)
				.reference(reference).note(note).createdBy(currentUser()).build());
	}

	/**
	 * Resolves the currently-authenticated User.
	 *
	 * <p>CustomUserDetails is stateless (id + email + roles + permissions only), so we
	 * look up the entity by id. getReferenceById returns a lazy Hibernate proxy — no
	 * SELECT fires unless a field is touched, and for StockMovement.created_by only the
	 * FK id is needed. So this is effectively zero-extra-query.</p>
	 */
	private User currentUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated()) {
			return null;
		}
		if (!(auth.getPrincipal() instanceof CustomUserDetails details)) {
			return null;
		}
		Long userId = details.getId();
		if (userId == null) {
			return null;
		}
		return userRepository.getReferenceById(userId);
	}

	private InventoryResponse toResponse(Inventory inv) {
		return InventoryResponse.builder().id(inv.getId())
				.variantId(inv.getVariant() != null ? inv.getVariant().getId() : null)
				.variantSku(inv.getVariant() != null ? inv.getVariant().getSku() : null)
				.warehouseId(inv.getWarehouse() != null ? inv.getWarehouse().getId() : null)
				.warehouseCode(inv.getWarehouse() != null ? inv.getWarehouse().getCode() : null)
				.quantity(inv.getQuantity()).reserved(inv.getReserved()).available(inv.available())
				.reorderPoint(inv.getReorderPoint()).build();
	}

	private StockMovementResponse toMovementResponse(StockMovement m) {
		return StockMovementResponse.builder().id(m.getId()).inventoryId(m.getInventory().getId()).type(m.getType())
				.quantityChange(m.getQuantityChange()).reference(m.getReference()).note(m.getNote())
				.createdBy(m.getCreatedBy() != null ? m.getCreatedBy().getEmail() : null).createdAt(m.getCreatedAt())
				.build();
	}
}
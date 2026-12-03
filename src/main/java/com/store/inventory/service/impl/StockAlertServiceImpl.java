package com.store.inventory.service.impl;

import com.store.common.exception.ResourceNotFoundException;
import com.store.inventory.dto.StockAlertResponse;
import com.store.inventory.entity.Inventory;
import com.store.inventory.entity.StockAlert;
import com.store.inventory.enums.AlertTypeEnum;
import com.store.inventory.repository.StockAlertRepository;
import com.store.inventory.service.StockAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StockAlertServiceImpl implements StockAlertService {

	private final StockAlertRepository alertRepository;

	@Override
	public List<StockAlertResponse> listActive() {
		return alertRepository.findAllByResolvedFalseOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
	}

	@Override
	public void resolve(Long alertId) {
		StockAlert a = alertRepository.findById(alertId)
				.orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + alertId));
		a.setResolved(true);
		a.setResolvedAt(Instant.now());
		alertRepository.save(a);
	}

	@Override
	public void checkAndCreate(Inventory inv) {
		int available = inv.available();

		if (available == 0 && !alertRepository.existsByInventoryIdAndTypeAndResolvedFalse(inv.getId(),
				AlertTypeEnum.OUT_OF_STOCK)) {
			alertRepository.save(StockAlert.builder().inventory(inv).type(AlertTypeEnum.OUT_OF_STOCK).build());
		} else if (available > 0 && available <= inv.getReorderPoint()
				&& !alertRepository.existsByInventoryIdAndTypeAndResolvedFalse(inv.getId(), AlertTypeEnum.LOW_STOCK)) {
			alertRepository.save(StockAlert.builder().inventory(inv).type(AlertTypeEnum.LOW_STOCK).build());
		}
	}

	private StockAlertResponse toResponse(StockAlert a) {
		Inventory inv = a.getInventory();
		return StockAlertResponse.builder().id(a.getId()).inventoryId(inv.getId())
				.variantSku(inv.getVariant() != null ? inv.getVariant().getSku() : null)
				.warehouseCode(inv.getWarehouse() != null ? inv.getWarehouse().getCode() : null).type(a.getType())
				.available(inv.available()).resolved(a.getResolved()).createdAt(a.getCreatedAt()).build();
	}
}
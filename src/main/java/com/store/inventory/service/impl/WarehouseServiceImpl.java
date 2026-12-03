package com.store.inventory.service.impl;

import com.store.common.dto.PageResponse;
import com.store.common.exception.DuplicateResourceException;
import com.store.common.exception.ResourceNotFoundException;
import com.store.inventory.dto.CreateWarehouseRequest;
import com.store.inventory.dto.UpdateWarehouseRequest;
import com.store.inventory.dto.WarehouseResponse;
import com.store.inventory.entity.Warehouse;
import com.store.inventory.enums.WarehouseStatusEnum;
import com.store.inventory.repository.WarehouseRepository;
import com.store.inventory.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class WarehouseServiceImpl implements WarehouseService {

	private final WarehouseRepository warehouseRepository;

	@Override
	public PageResponse<WarehouseResponse> list(int page, int size) {
		Page<Warehouse> p = warehouseRepository.findAll(PageRequest.of(page, size));
		return PageResponse.<WarehouseResponse>builder().content(p.getContent().stream().map(this::toResponse).toList())
				.page(p.getNumber()).size(p.getSize()).totalElements(p.getTotalElements()).totalPages(p.getTotalPages())
				.build();
	}

	@Override
	public WarehouseResponse get(Long id) {
		return toResponse(find(id));
	}

	@Override
	public WarehouseResponse create(CreateWarehouseRequest req) {
		if (warehouseRepository.existsByCode(req.getCode())) {
			throw new DuplicateResourceException("Warehouse code already exists: " + req.getCode());
		}
		Warehouse w = Warehouse.builder().code(req.getCode()).name(req.getName()).addressLine(req.getAddressLine())
				.city(req.getCity()).country(req.getCountry()).phone(req.getPhone()).status(WarehouseStatusEnum.ACTIVE)
				.build();
		return toResponse(warehouseRepository.save(w));
	}

	@Override
	public WarehouseResponse update(Long id, UpdateWarehouseRequest req) {
		Warehouse w = find(id);
		if (req.getName() != null)
			w.setName(req.getName());
		if (req.getAddressLine() != null)
			w.setAddressLine(req.getAddressLine());
		if (req.getCity() != null)
			w.setCity(req.getCity());
		if (req.getCountry() != null)
			w.setCountry(req.getCountry());
		if (req.getPhone() != null)
			w.setPhone(req.getPhone());
		if (req.getStatus() != null)
			w.setStatus(req.getStatus());
		return toResponse(warehouseRepository.save(w));
	}

	@Override
	public void delete(Long id) {
		warehouseRepository.delete(find(id));
	}

	private Warehouse find(Long id) {
		return warehouseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + id));
	}

	private WarehouseResponse toResponse(Warehouse w) {
		return WarehouseResponse.builder().id(w.getId()).code(w.getCode()).name(w.getName())
				.addressLine(w.getAddressLine()).city(w.getCity()).country(w.getCountry()).phone(w.getPhone())
				.status(w.getStatus()).build();
	}
}
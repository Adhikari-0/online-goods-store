package com.store.inventory.service;

import com.store.common.dto.PageResponse;
import com.store.inventory.dto.CreateWarehouseRequest;
import com.store.inventory.dto.UpdateWarehouseRequest;
import com.store.inventory.dto.WarehouseResponse;

public interface WarehouseService {
	PageResponse<WarehouseResponse> list(int page, int size);

	WarehouseResponse get(Long id);

	WarehouseResponse create(CreateWarehouseRequest request);

	WarehouseResponse update(Long id, UpdateWarehouseRequest request);

	void delete(Long id);
}
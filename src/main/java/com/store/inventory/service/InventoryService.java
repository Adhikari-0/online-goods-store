package com.store.inventory.service;

import com.store.inventory.dto.*;

import java.util.List;

public interface InventoryService {
	InventoryResponse create(CreateInventoryRequest request);

	InventoryResponse get(Long id);

	List<InventoryResponse> listByVariant(Long variantId);

	List<StockMovementResponse> movements(Long inventoryId);

	InventoryResponse adjust(AdjustStockRequest request);

	Long reserve(ReserveStockRequest request);

	void release(ReleaseStockRequest request);

	void commit(CommitStockRequest request);

	InventoryResponse receive(ReceiveStockRequest request);
}
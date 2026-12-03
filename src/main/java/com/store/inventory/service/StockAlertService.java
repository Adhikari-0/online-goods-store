package com.store.inventory.service;

import com.store.inventory.dto.StockAlertResponse;
import com.store.inventory.entity.Inventory;

import java.util.List;

public interface StockAlertService {
	List<StockAlertResponse> listActive();

	void resolve(Long alertId);

	void checkAndCreate(Inventory inventory);
}
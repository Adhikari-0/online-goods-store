package com.store.inventory.repository;

import com.store.inventory.entity.StockAlert;
import com.store.inventory.enums.AlertTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {
	List<StockAlert> findAllByResolvedFalseOrderByCreatedAtDesc();

	boolean existsByInventoryIdAndTypeAndResolvedFalse(Long inventoryId, AlertTypeEnum type);
}
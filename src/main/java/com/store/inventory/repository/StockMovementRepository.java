package com.store.inventory.repository;

import com.store.inventory.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
	List<StockMovement> findAllByInventoryIdOrderByCreatedAtDesc(Long inventoryId);
}
package com.store.inventory.repository;

import com.store.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	Optional<Inventory> findByVariantIdAndWarehouseId(Long variantId, Long warehouseId);

	List<Inventory> findAllByVariantId(Long variantId);

	@Query("SELECT i FROM Inventory i WHERE i.warehouse.id = :warehouseId")
	List<Inventory> findAllByWarehouse(@Param("warehouseId") Long warehouseId);

	@Query("SELECT i FROM Inventory i WHERE (i.quantity - i.reserved) <= i.reorderPoint")
	List<Inventory> findLowStock();
}
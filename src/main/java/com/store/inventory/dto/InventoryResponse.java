package com.store.inventory.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InventoryResponse {
	private Long id;
	private Long variantId;
	private String variantSku;
	private Long warehouseId;
	private String warehouseCode;
	private Integer quantity;
	private Integer reserved;
	private Integer available;
	private Integer reorderPoint;
}
package com.store.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class CreateInventoryRequest {
	@NotNull
	private Long variantId;
	@NotNull
	private Long warehouseId;
	@PositiveOrZero
	private Integer quantity;
	@PositiveOrZero
	private Integer reorderPoint;
}
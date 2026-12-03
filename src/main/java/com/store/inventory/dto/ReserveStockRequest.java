package com.store.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ReserveStockRequest {
	@NotNull
	private Long variantId;
	@NotNull
	private Long warehouseId;
	@NotNull
	@Positive
	private Integer quantity;
	@NotNull
	private Long orderId;
}
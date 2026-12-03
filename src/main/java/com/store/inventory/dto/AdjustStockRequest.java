package com.store.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdjustStockRequest {
	@NotNull
	private Long inventoryId;
	@NotNull
	private Integer delta;
	private String reason;
}
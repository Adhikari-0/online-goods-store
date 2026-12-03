package com.store.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReleaseStockRequest {
	@NotNull
	private Long reservationId;
}
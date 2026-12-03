package com.store.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommitStockRequest {
	@NotNull
	private Long reservationId;
}
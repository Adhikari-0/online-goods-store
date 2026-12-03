package com.store.inventory.dto;

import com.store.inventory.enums.StockMovementTypeEnum;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class StockMovementResponse {
	private Long id;
	private Long inventoryId;
	private StockMovementTypeEnum type;
	private Integer quantityChange;
	private String reference;
	private String note;
	private String createdBy;
	private Instant createdAt;
}
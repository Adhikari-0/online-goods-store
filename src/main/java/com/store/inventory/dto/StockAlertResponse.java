package com.store.inventory.dto;

import com.store.inventory.enums.AlertTypeEnum;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class StockAlertResponse {
	private Long id;
	private Long inventoryId;
	private String variantSku;
	private String warehouseCode;
	private AlertTypeEnum type;
	private Integer available;
	private Boolean resolved;
	private Instant createdAt;
}
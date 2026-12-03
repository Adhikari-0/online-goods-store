package com.store.inventory.dto;

import com.store.inventory.enums.WarehouseStatusEnum;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WarehouseResponse {
	private Long id;
	private String code;
	private String name;
	private String addressLine;
	private String city;
	private String country;
	private String phone;
	private WarehouseStatusEnum status;
}
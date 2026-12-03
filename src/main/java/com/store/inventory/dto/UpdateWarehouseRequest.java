package com.store.inventory.dto;

import com.store.inventory.enums.WarehouseStatusEnum;
import lombok.Data;

@Data
public class UpdateWarehouseRequest {
	private String name;
	private String addressLine;
	private String city;
	private String country;
	private String phone;
	private WarehouseStatusEnum status;
}
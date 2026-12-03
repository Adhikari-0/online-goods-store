package com.store.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateWarehouseRequest {
    @NotBlank private String code;
    @NotBlank private String name;
    private String addressLine;
    private String city;
    private String country;
    private String phone;
}
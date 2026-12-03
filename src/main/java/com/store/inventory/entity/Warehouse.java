package com.store.inventory.entity;

import com.store.inventory.enums.WarehouseStatusEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "warehouses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Warehouse {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String code;

	@Column(nullable = false)
	private String name;

	private String addressLine;
	private String city;
	private String country;
	private String phone;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private WarehouseStatusEnum status = WarehouseStatusEnum.ACTIVE;

	private Instant createdAt;
	private Instant updatedAt;

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
		this.updatedAt = this.createdAt;
	}

	@PreUpdate
	void onUpdate() {
		this.updatedAt = Instant.now();
	}
}
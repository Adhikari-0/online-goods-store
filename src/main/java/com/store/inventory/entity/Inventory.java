package com.store.inventory.entity;

import com.store.catalog.entity.ProductVariant;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "inventory", uniqueConstraints = @UniqueConstraint(columnNames = { "variant_id", "warehouse_id" }))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "variant_id", nullable = false)
	private ProductVariant variant;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "warehouse_id", nullable = false)
	private Warehouse warehouse;

	@Column(nullable = false)
	private Integer quantity = 0;

	@Column(nullable = false)
	private Integer reserved = 0;

	@Column(nullable = false)
	private Integer reorderPoint = 5;

	@Version
	private Long version;

	private Instant updatedAt;

	@PrePersist
	@PreUpdate
	void touch() {
		this.updatedAt = Instant.now();
	}

	public int available() {
		return Math.max(0, quantity - reserved);
	}
}
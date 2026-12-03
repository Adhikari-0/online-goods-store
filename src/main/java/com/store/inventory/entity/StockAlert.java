package com.store.inventory.entity;

import com.store.inventory.enums.AlertTypeEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "stock_alerts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockAlert {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "inventory_id", nullable = false)
	private Inventory inventory;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AlertTypeEnum type;

	@Builder.Default
	@Column(nullable = false)
	private Boolean resolved = false;

	private Instant createdAt;
	private Instant resolvedAt;

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}
}
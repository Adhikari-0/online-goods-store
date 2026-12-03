package com.store.inventory.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "reservations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "inventory_id", nullable = false)
	private Inventory inventory;

	@Column(nullable = false)
	private Long orderId;

	@Column(nullable = false)
	private Integer quantity;

	@Builder.Default
	@Column(nullable = false)
	private Boolean released = false;

	@Builder.Default
	@Column(nullable = false)
	private Boolean committed = false;

	private Instant createdAt;
	private Instant closedAt;

	@PrePersist
	void onCreate() {
		this.createdAt = Instant.now();
	}
}
package com.store.inventory.controller;

import com.store.inventory.dto.*;
import com.store.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

	private final InventoryService inventoryService;

	@GetMapping("/{id}")
	public ResponseEntity<InventoryResponse> get(@PathVariable Long id) {
		return ResponseEntity.ok(inventoryService.get(id));
	}

	@GetMapping("/by-variant/{variantId}")
	public ResponseEntity<List<InventoryResponse>> listByVariant(@PathVariable Long variantId) {
		return ResponseEntity.ok(inventoryService.listByVariant(variantId));
	}

	@GetMapping("/{id}/movements")
	public ResponseEntity<List<StockMovementResponse>> movements(@PathVariable Long id) {
		return ResponseEntity.ok(inventoryService.movements(id));
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN','VENDOR')")
	public ResponseEntity<InventoryResponse> create(@Valid @RequestBody CreateInventoryRequest req) {
		return ResponseEntity.ok(inventoryService.create(req));
	}

	@PostMapping("/adjust")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<InventoryResponse> adjust(@Valid @RequestBody AdjustStockRequest req) {
		return ResponseEntity.ok(inventoryService.adjust(req));
	}

	@PostMapping("/reserve")
	public ResponseEntity<Map<String, Long>> reserve(@Valid @RequestBody ReserveStockRequest req) {
		Long reservationId = inventoryService.reserve(req);
		return ResponseEntity.ok(Map.of("reservationId", reservationId));
	}

	@PostMapping("/release")
	public ResponseEntity<Void> release(@Valid @RequestBody ReleaseStockRequest req) {
		inventoryService.release(req);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/commit")
	public ResponseEntity<Void> commit(@Valid @RequestBody CommitStockRequest req) {
		inventoryService.commit(req);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/receive")
	@PreAuthorize("hasAnyRole('ADMIN','VENDOR')")
	public ResponseEntity<InventoryResponse> receive(@Valid @RequestBody ReceiveStockRequest req) {
		return ResponseEntity.ok(inventoryService.receive(req));
	}
}
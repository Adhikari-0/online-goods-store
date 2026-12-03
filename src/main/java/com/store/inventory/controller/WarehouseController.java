package com.store.inventory.controller;

import com.store.common.dto.PageResponse;
import com.store.inventory.dto.CreateWarehouseRequest;
import com.store.inventory.dto.UpdateWarehouseRequest;
import com.store.inventory.dto.WarehouseResponse;
import com.store.inventory.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

	private final WarehouseService warehouseService;

	@GetMapping
	public ResponseEntity<PageResponse<WarehouseResponse>> list(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return ResponseEntity.ok(warehouseService.list(page, size));
	}

	@GetMapping("/{id}")
	public ResponseEntity<WarehouseResponse> get(@PathVariable Long id) {
		return ResponseEntity.ok(warehouseService.get(id));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<WarehouseResponse> create(@Valid @RequestBody CreateWarehouseRequest req) {
		return ResponseEntity.ok(warehouseService.create(req));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<WarehouseResponse> update(@PathVariable Long id, @RequestBody UpdateWarehouseRequest req) {
		return ResponseEntity.ok(warehouseService.update(id, req));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		warehouseService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
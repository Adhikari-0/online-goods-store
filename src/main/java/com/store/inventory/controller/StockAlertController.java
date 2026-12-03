package com.store.inventory.controller;

import com.store.inventory.dto.StockAlertResponse;
import com.store.inventory.service.StockAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory/alerts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','VENDOR')")
public class StockAlertController {

	private final StockAlertService stockAlertService;

	@GetMapping
	public ResponseEntity<List<StockAlertResponse>> listActive() {
		return ResponseEntity.ok(stockAlertService.listActive());
	}

	@PostMapping("/{id}/resolve")
	public ResponseEntity<Void> resolve(@PathVariable Long id) {
		stockAlertService.resolve(id);
		return ResponseEntity.noContent().build();
	}
}
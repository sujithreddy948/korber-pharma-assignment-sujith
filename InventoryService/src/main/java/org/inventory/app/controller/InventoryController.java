package org.inventory.app.controller;

import org.inventory.app.dto.InventoryResponse;
import org.inventory.app.dto.InventoryUpdateRequest;
import org.inventory.app.dto.InventoryUpdateResponse;
import org.inventory.app.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
	private final InventoryService inventoryService;

	public InventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping("/{productId}")
	public ResponseEntity<InventoryResponse> getAllInventory(@PathVariable Long productId) {
		System.out.println("product Id ="+productId);
		InventoryResponse inventoryResponse = inventoryService.getAllInventorySortedByExpiryDate(productId);
		return ResponseEntity.ok(inventoryResponse);
	}

	@PostMapping("/update")
    public ResponseEntity<InventoryUpdateResponse> updateInventory(@RequestBody InventoryUpdateRequest request) {
        InventoryUpdateResponse response = inventoryService.updateInventory(request);
        return ResponseEntity.ok(response);
    }
}

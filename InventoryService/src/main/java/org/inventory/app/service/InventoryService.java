package org.inventory.app.service;

import java.util.ArrayList;
import java.util.List;

import org.inventory.app.dto.InventoryBatch;
import org.inventory.app.dto.InventoryResponse;
import org.inventory.app.dto.InventoryUpdateRequest;
import org.inventory.app.dto.InventoryUpdateResponse;
import org.inventory.app.factory.InventoryFactory;
import org.inventory.app.model.Inventory;
import org.inventory.app.repo.InventoryRepository;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

	private final InventoryRepository inventoryRepository;
	private final InventoryFactory inventoryFactory;

	public InventoryService(InventoryRepository inventoryRepository, InventoryFactory inventoryFactory) {
		this.inventoryRepository = inventoryRepository;
		this.inventoryFactory = inventoryFactory;
	}

	public InventoryResponse getAllInventorySortedByExpiryDate(Long productId) {
		List<Inventory> inventoryList = inventoryRepository.findByProductId(productId);
		List<Inventory> sortedInventories = inventoryFactory.sortByExpiryDate(inventoryList);
		
		List<InventoryBatch> batchList=new ArrayList<>();
		sortedInventories.forEach(inventory->{
			batchList.add(new InventoryBatch(inventory.getBatchId(),inventory.getQuantity(),inventory.getExpiryDate()));
		});
		
		InventoryResponse inventoryResponse = new InventoryResponse();
		inventoryResponse.setProductId(productId);
		inventoryResponse.setProductName(inventoryList.get(0).getProductName());
		inventoryResponse.setBatches(batchList);
		
		return inventoryResponse;
	}

	public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
		List<Inventory> inventoryList = inventoryRepository.findByProductId(request.getProductId());
		List<Inventory> sortedBatches = inventoryFactory.sortByExpiryDate(inventoryList);

	    int orderQty = request.getQuantity();
	    List<Long> reservedBatchIds = new ArrayList<>();

	    for (Inventory batch : sortedBatches) {
	        int available = batch.getQuantity();
	        if (available > 0) {
	            reservedBatchIds.add(batch.getBatchId());
	            if (orderQty >= available) {
	                orderQty = orderQty-available;
	                batch.setQuantity(0);
	            } else {
	                batch.setQuantity(available-orderQty);
	                orderQty = 0;
	            }
	        }
	    }

	    inventoryRepository.saveAll(sortedBatches);

	    InventoryUpdateResponse response = new InventoryUpdateResponse();
	    response.setProductId(request.getProductId());
	    response.setProductName(inventoryList.get(0).getProductName());
	    response.setReservedBatchIds(reservedBatchIds);
	    response.setMessage("Inventory reserved.");

	    return response;
	}
}

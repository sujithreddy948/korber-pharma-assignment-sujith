package org.inventory.app.dto;

import java.util.List;

import lombok.Data;

@Data
public class InventoryResponse {

	private long productId;
	private String productName;
	private List<InventoryBatch> batches;
}

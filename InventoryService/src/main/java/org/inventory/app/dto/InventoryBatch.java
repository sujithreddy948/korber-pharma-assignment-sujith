package org.inventory.app.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class InventoryBatch {
	private long batchId;
	private int quantity;
	private LocalDate expiryDate;

}

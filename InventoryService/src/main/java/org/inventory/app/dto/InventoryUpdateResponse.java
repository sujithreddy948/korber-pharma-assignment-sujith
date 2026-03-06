package org.inventory.app.dto;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InventoryUpdateResponse {
	private Long productId;
	private String productName;
	private List<Long> reservedBatchIds;
    private String message;
}

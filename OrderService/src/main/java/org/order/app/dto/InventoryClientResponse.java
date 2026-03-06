package org.order.app.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryClientResponse {
	private Long productId;
	private String productName;
	private List<Long> reservedBatchIds;
    private String message;
}

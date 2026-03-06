package org.order.app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryClientRequest {
	private long productId;
	private int quantity;

}

package org.inventory.app.factory;

import java.util.List;

import org.inventory.app.model.Inventory;

public interface InventoryFactory {
	
	List<Inventory> sortByExpiryDate(List<Inventory> inventoryList);

}

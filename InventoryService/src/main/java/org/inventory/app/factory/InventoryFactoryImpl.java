package org.inventory.app.factory;

import java.util.List;

import org.inventory.app.model.Inventory;
import org.springframework.stereotype.Service;

@Service
public class InventoryFactoryImpl implements InventoryFactory {

	@Override
	public List<Inventory> sortByExpiryDate(List<Inventory> inventoryList) {
		inventoryList.sort((i1, i2) -> i1.getExpiryDate().compareTo(i2.getExpiryDate()));
		return inventoryList;
	}


}

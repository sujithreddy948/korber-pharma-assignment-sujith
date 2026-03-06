package org.order.app.client;

import org.order.app.dto.InventoryClientResponse;
import org.order.app.dto.InventoryClientRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class InventoryClient {

	private final RestTemplate restTemplate = new RestTemplate();

    public InventoryClientResponse updateInventory(Long productId, Integer quantity) {

        InventoryClientRequest request = new InventoryClientRequest();
        request.setProductId(productId);
        request.setQuantity(quantity);

        return restTemplate.postForObject(
                "http://localhost:8082/inventory/update",
                request,
                InventoryClientResponse.class
        );
    }

}

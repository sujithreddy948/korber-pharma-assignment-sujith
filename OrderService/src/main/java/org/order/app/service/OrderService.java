package org.order.app.service;

import java.time.LocalDate;

import org.order.app.client.InventoryClient;
import org.order.app.dto.InventoryClientResponse;
import org.order.app.dto.OrderRequest;
import org.order.app.dto.OrderResponse;
import org.order.app.model.Order;
import org.order.app.repo.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    public OrderService(OrderRepository orderRepository,
                        InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    public OrderResponse placeOrder(OrderRequest request) {
        InventoryClientResponse inventoryClientResponse=inventoryClient.updateInventory(request.getProductId(),request.getQuantity());

        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setProductName(inventoryClientResponse.getProductName());
        order.setQuantity(request.getQuantity());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());
        Order savedOrder = orderRepository.save(order);
        
        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setOrderId(savedOrder.getOrderId());
        orderResponse.setProductId(savedOrder.getProductId());
        orderResponse.setProductName(savedOrder.getProductName());
        orderResponse.setQuantity(savedOrder.getQuantity());
        orderResponse.setStatus(savedOrder.getStatus());
        orderResponse.setReservedFromBatchIds(inventoryClientResponse.getReservedBatchIds());
        orderResponse.setMessage("Order placed. "+ inventoryClientResponse.getMessage());
        
		return orderResponse;

    }
}

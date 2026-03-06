package org.order.app.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.order.app.client.InventoryClient;
import org.order.app.dto.InventoryClientResponse;
import org.order.app.dto.OrderRequest;
import org.order.app.dto.OrderResponse;
import org.order.app.model.Order;
import org.order.app.repo.OrderRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("Should successfully place an order when inventory is reserved")
    void placeOrder_Success() {
        OrderRequest request = new OrderRequest(500L, 2);
        
        InventoryClientResponse mockInvResponse = new InventoryClientResponse();
        mockInvResponse.setProductName("Iphone 16");
        mockInvResponse.setReservedBatchIds(List.of(101L));
        mockInvResponse.setMessage("Inventory reserved.");

        Order savedOrder = new Order();
        savedOrder.setOrderId(1L);
        savedOrder.setProductId(500L);
        savedOrder.setProductName("Iphone 16");
        savedOrder.setQuantity(2);
        savedOrder.setStatus("PLACED");

        when(inventoryClient.updateInventory(500L, 2)).thenReturn(mockInvResponse);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.placeOrder(request);
        assertThat(response.getOrderId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo("PLACED");
        assertThat(response.getReservedFromBatchIds()).containsExactly(101L);
        assertThat(response.getMessage()).contains("Inventory reserved.");
        
        verify(inventoryClient).updateInventory(500L, 2);
        verify(orderRepository).save(any(Order.class));
    }
}
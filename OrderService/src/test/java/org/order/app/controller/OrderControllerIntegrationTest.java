package org.order.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.order.app.client.InventoryClient;
import org.order.app.dto.InventoryClientResponse;
import org.order.app.dto.OrderRequest;
import org.order.app.model.Order;
import org.order.app.repo.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderRepository orderRepository;

    @MockitoBean 
    private InventoryClient inventoryClient;

    @BeforeEach
    void cleanDatabase() {
        orderRepository.deleteAll();
    }

    @Test
    void shouldSaveToH2WhenOrderIsPlacedViaController() throws Exception {
        OrderRequest request = new OrderRequest(500L, 5);
        
        InventoryClientResponse mockInvResponse = new InventoryClientResponse();
        mockInvResponse.setProductName("Iphone 16");
        mockInvResponse.setReservedBatchIds(List.of(101L));
        mockInvResponse.setMessage("Inventory reserved.");

        when(inventoryClient.updateInventory(anyLong(), anyInt())).thenReturn(mockInvResponse);

        mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.productName").value("Iphone 16"));

         List<Order> allOrders = orderRepository.findAll();
        assertThat(allOrders).hasSize(1);
        assertThat(allOrders.get(0).getProductId()).isEqualTo(500L);
        assertThat(allOrders.get(0).getStatus()).isEqualTo("PLACED");
    }
}
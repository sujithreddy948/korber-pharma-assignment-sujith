package org.inventory.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.inventory.app.dto.InventoryUpdateRequest;
import org.inventory.app.model.Inventory;
import org.inventory.app.repo.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        inventoryRepository.deleteAll();
        Inventory batch1 = new Inventory(1L, 500L, "Iphone 16", 10, LocalDate.now().plusDays(5));
        Inventory batch2 = new Inventory(2L, 500L, "Iphone 16", 20, LocalDate.now().plusDays(10));
        inventoryRepository.saveAll(List.of(batch1, batch2));
    }

    @Test
    @DisplayName("GET /inventory/{id} - Should return 200 and valid JSON")
    void shouldReturnInventoryStatus() throws Exception {
        mockMvc.perform(get("/inventory/500")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(500))
                .andExpect(jsonPath("$.productName").value("Iphone 16"))
                .andExpect(jsonPath("$.batches", hasSize(2)))
                .andExpect(jsonPath("$.batches[0].quantity").value(10));
    }

    @Test
    @DisplayName("POST /inventory/update - Should reduce stock and return 200")
    void shouldUpdateInventorySuccessfully() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(500L, 15);

        mockMvc.perform(post("/inventory/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservedBatchIds", hasSize(2)))
                .andExpect(jsonPath("$.message").value("Inventory reserved."));
        List<Inventory> updatedInventory = inventoryRepository.findByProductId(500L);
        assertThat(updatedInventory.stream()
                .filter(i -> i.getBatchId().equals(1L))
                .findFirst().get().getQuantity()).isEqualTo(0);
        
        assertThat(updatedInventory.stream()
                .filter(i -> i.getBatchId().equals(2L))
                .findFirst().get().getQuantity()).isEqualTo(15);
    }
}

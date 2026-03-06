package org.inventory.app.service;

import org.inventory.app.dto.InventoryResponse;
import org.inventory.app.dto.InventoryUpdateRequest;
import org.inventory.app.dto.InventoryUpdateResponse;
import org.inventory.app.factory.InventoryFactory;
import org.inventory.app.model.Inventory;
import org.inventory.app.repo.InventoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryFactory inventoryFactory;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    @DisplayName("Should return sorted inventory response for a given product ID")
    void getAllInventorySortedByExpiryDate_Success() {
        Long productId = 1L;
        Inventory item1 = new Inventory(101L, productId, "Laptop", 10, LocalDate.now().plusDays(10));
        List<Inventory> mockList = Collections.singletonList(item1);

        when(inventoryRepository.findByProductId(productId)).thenReturn(mockList);
        when(inventoryFactory.sortByExpiryDate(mockList)).thenReturn(mockList);

        InventoryResponse response = inventoryService.getAllInventorySortedByExpiryDate(productId);
        assertThat(response).isNotNull();
        assertThat(response.getProductId()).isEqualTo(productId);
        assertThat(response.getProductName()).isEqualTo("Laptop");
        assertThat(response.getBatches()).hasSize(1);
        assertThat(response.getBatches().get(0).getBatchId()).isEqualTo(101L);
        
        verify(inventoryRepository).findByProductId(productId);
        verify(inventoryFactory).sortByExpiryDate(anyList());
    }

    @Test
    @DisplayName("Should reduce inventory quantities across multiple batches")
    void updateInventory_MultipleBatches_ReducesQuantity() {
        Long productId = 1L;
        InventoryUpdateRequest request = new InventoryUpdateRequest(productId, 15);
        
        Inventory batch1 = new Inventory(101L, productId, "Laptop", 10, LocalDate.now().plusDays(5));
        Inventory batch2 = new Inventory(102L, productId, "Laptop", 20, LocalDate.now().plusDays(10));
        List<Inventory> inventoryList = Arrays.asList(batch1, batch2);

        when(inventoryRepository.findByProductId(productId)).thenReturn(inventoryList);
        when(inventoryFactory.sortByExpiryDate(inventoryList)).thenReturn(inventoryList);

        InventoryUpdateResponse response = inventoryService.updateInventory(request);
        assertThat(batch1.getQuantity()).isEqualTo(0);
        assertThat(batch2.getQuantity()).isEqualTo(15);
        assertThat(response.getReservedBatchIds()).containsExactly(101L, 102L);
        
        verify(inventoryRepository).saveAll(inventoryList);
    }

    @Test
    @DisplayName("Should reserve only one batch if quantity is sufficient")
    void updateInventory_SingleBatch_SufficientStock() {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1L, 5);
        Inventory batch1 = new Inventory(101L, 1L, "Laptop", 10, LocalDate.now());
        
        when(inventoryRepository.findByProductId(1L)).thenReturn(List.of(batch1));
        when(inventoryFactory.sortByExpiryDate(anyList())).thenReturn(List.of(batch1));

        InventoryUpdateResponse response = inventoryService.updateInventory(request);
        assertThat(batch1.getQuantity()).isEqualTo(5);
        assertThat(response.getReservedBatchIds()).hasSize(1);
        assertThat(response.getReservedBatchIds()).contains(101L);
    }
}

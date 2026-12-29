package com.hospital.backend.supplychain;

import com.hospital.backend.dto.supplychain.ReorderSuggestionDTO;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.SupplierCatalogPrice;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import com.hospital.backend.repository.supplychain.SupplierCatalogPriceRepository;
import com.hospital.backend.service.supplychain.ReorderSuggestionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReorderSuggestionServiceTest {

    @Mock
    private StockBalanceRepository balanceRepository;
    @Mock
    private SupplierCatalogPriceRepository catalogPriceRepository;

    @InjectMocks
    private ReorderSuggestionService service;

    @Test
    void calculatesSuggestionsOnlyForItemsAtOrBelowReorderLevel() {
        StockBalance low = StockBalance.builder()
                .itemId("item-low").sku("SKU-LOW").locationId("loc-1")
                .onHandQuantity(new BigDecimal("15")).reservedQuantity(new BigDecimal("5"))
                .availableQuantity(new BigDecimal("10")).reorderLevel(new BigDecimal("20")).build();
        StockBalance ok = StockBalance.builder()
                .itemId("item-ok").sku("SKU-OK").locationId("loc-1")
                .onHandQuantity(new BigDecimal("50")).reservedQuantity(BigDecimal.ZERO)
                .availableQuantity(new BigDecimal("50")).reorderLevel(new BigDecimal("20")).build();

        when(balanceRepository.findByFacilityIdAndLocationId("FAC-1", "loc-1")).thenReturn(List.of(low, ok));
        when(catalogPriceRepository.findByFacilityIdAndItemIdAndActiveTrueOrderByQuotedUnitPriceLkrAsc("FAC-1", "item-low"))
                .thenReturn(List.of(SupplierCatalogPrice.builder().leadTimeDays(5).build()));

        List<ReorderSuggestionDTO> result = service.generateSuggestions("FAC-1", "loc-1");
        assertEquals(1, result.size());
        assertEquals("SKU-LOW", result.get(0).getSku());
        assertEquals(new BigDecimal("30"), result.get(0).getSuggestedOrderQuantity());
        assertEquals(5, result.get(0).getSupplierLeadTimeDays());
        assertFalse(result.get(0).isApprovedPurchaseRequest());
    }
}

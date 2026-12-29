package com.hospital.backend.supplychain;

import com.hospital.backend.model.supplychain.SupplierCatalogPrice;
import com.hospital.backend.repository.supplychain.SupplierCatalogPriceRepository;
import com.hospital.backend.service.supplychain.SupplierCatalogPriceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplierCatalogPriceServiceTest {

    @Mock
    private SupplierCatalogPriceRepository catalogPriceRepository;

    @InjectMocks
    private SupplierCatalogPriceService service;

    @Test
    void preservesPriceHistoryByClosingPriorQuoteWhenNewPricePublished() {
        SupplierCatalogPrice oldQuote = SupplierCatalogPrice.builder()
                .id("p1").facilityId("FAC-1").supplierId("sup-1").itemId("item-1")
                .quotedUnitPriceLkr(new BigDecimal("100.00"))
                .effectiveFrom(LocalDate.of(2026, 1, 1))
                .active(true).build();

        when(catalogPriceRepository.findByFacilityIdAndSupplierIdAndItemIdOrderByEffectiveFromDesc("FAC-1", "sup-1", "item-1"))
                .thenReturn(List.of(oldQuote));
        when(catalogPriceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupplierCatalogPrice nextQuote = SupplierCatalogPrice.builder()
                .supplierId("sup-1").itemId("item-1")
                .quotedUnitPriceLkr(new BigDecimal("115.00"))
                .effectiveFrom(LocalDate.of(2026, 12, 29))
                .build();

        SupplierCatalogPrice saved = service.publishQuotedPrice("FAC-1", nextQuote);
        assertFalse(oldQuote.isActive());
        assertEquals(LocalDate.of(2026, 12, 28), oldQuote.getEffectiveTo());
        assertTrue(saved.isActive());
        assertEquals(new BigDecimal("115.00"), saved.getQuotedUnitPriceLkr());
    }
}

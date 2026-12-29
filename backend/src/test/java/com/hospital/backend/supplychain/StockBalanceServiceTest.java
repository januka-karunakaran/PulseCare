package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import com.hospital.backend.service.supplychain.StockBalanceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockBalanceServiceTest {

    @Mock
    private StockBalanceRepository balanceRepository;

    @InjectMocks
    private StockBalanceService balanceService;

    @Test
    void preventsNegativeStockAndUpdatesDerivedStatus() {
        StockBalance initial = StockBalance.builder()
                .id("bal-1").facilityId("FAC-1").itemId("item-1").locationId("loc-1")
                .onHandQuantity(new BigDecimal("10")).reservedQuantity(BigDecimal.ZERO)
                .quarantinedQuantity(BigDecimal.ZERO).reorderLevel(new BigDecimal("5"))
                .allowNegativeStock(false).build();

        when(balanceRepository.findByFacilityIdAndItemIdAndLocationId("FAC-1", "item-1", "loc-1"))
                .thenReturn(Optional.of(initial));
        when(balanceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(IllegalStateException.class, () ->
                balanceService.applyDelta("FAC-1", "item-1", "loc-1", "SKU-1",
                        new BigDecimal("-15"), BigDecimal.ZERO, BigDecimal.ZERO));

        StockBalance updated = balanceService.applyDelta("FAC-1", "item-1", "loc-1", "SKU-1",
                new BigDecimal("-6"), BigDecimal.ZERO, BigDecimal.ZERO);
        assertEquals(new BigDecimal("4"), updated.getAvailableQuantity());
        assertEquals(StockStatus.LOW_STOCK, updated.getStockStatus());
    }
}

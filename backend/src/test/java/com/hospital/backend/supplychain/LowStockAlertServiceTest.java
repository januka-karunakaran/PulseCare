package com.hospital.backend.supplychain;

import com.hospital.backend.model.supplychain.LowStockAlert;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.repository.supplychain.LowStockAlertRepository;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import com.hospital.backend.service.supplychain.LowStockAlertService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LowStockAlertServiceTest {

    @Mock
    private LowStockAlertRepository alertRepository;
    @Mock
    private StockBalanceRepository balanceRepository;

    @InjectMocks
    private LowStockAlertService service;

    @Test
    void avoidsDuplicateAlertsForUnchangedLowStockAndResolvesWhenReplenished() {
        StockBalance low = StockBalance.builder()
                .itemId("item-1").sku("SKU-1").locationId("loc-1")
                .availableQuantity(new BigDecimal("5")).reorderLevel(new BigDecimal("10")).build();
        when(balanceRepository.findByFacilityId("FAC-1")).thenReturn(List.of(low));
        when(alertRepository.findByFacilityIdAndItemIdAndLocationIdAndAlertStatusIn(
                "FAC-1", "item-1", "loc-1", List.of("OPEN", "ACKNOWLEDGED")))
                .thenReturn(Optional.of(LowStockAlert.builder().id("a-1").alertStatus("OPEN").build()));

        List<LowStockAlert> generated = service.evaluateAndGenerateAlerts("FAC-1");
        assertEquals(0, generated.size());

        low.setAvailableQuantity(new BigDecimal("25"));
        LowStockAlert existing = LowStockAlert.builder().id("a-1").alertStatus("OPEN").build();
        when(alertRepository.findByFacilityIdAndItemIdAndLocationIdAndAlertStatusIn(
                "FAC-1", "item-1", "loc-1", List.of("OPEN", "ACKNOWLEDGED")))
                .thenReturn(Optional.of(existing));
        when(alertRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.evaluateAndGenerateAlerts("FAC-1");
        assertEquals("RESOLVED", existing.getAlertStatus());
    }
}

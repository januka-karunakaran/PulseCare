package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.StockCountSession;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import com.hospital.backend.repository.supplychain.StockCountSessionRepository;
import com.hospital.backend.service.supplychain.StockCountService;
import com.hospital.backend.service.supplychain.StockLedgerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockCountServiceTest {

    @Mock
    private StockCountSessionRepository countRepository;
    @Mock
    private StockBalanceRepository balanceRepository;
    @Mock
    private StockLedgerService ledgerService;

    @InjectMocks
    private StockCountService service;

    @Test
    void masksExpectedQuantitiesInBlindCountAndReconcilesVariance() {
        StockBalance bal = StockBalance.builder()
                .itemId("item-1").sku("SKU-1").locationId("loc-1")
                .onHandQuantity(new BigDecimal("20")).build();
        when(balanceRepository.findByFacilityIdAndLocationId("FAC-1", "loc-1")).thenReturn(List.of(bal));
        when(countRepository.save(any())).thenAnswer(inv -> {
            StockCountSession s = inv.getArgument(0);
            if (s.getId() == null) s.setId("cnt-1");
            return s;
        });

        StockCountSession session = service.startSession("FAC-1", "loc-1", true, null, "counter-lead");
        when(countRepository.findById("cnt-1")).thenReturn(Optional.of(session));

        StockCountSession masked = service.getForCounter("FAC-1", "cnt-1");
        assertNull(masked.getLines().get(0).getExpectedQuantity());

        service.submitCounts("FAC-1", "cnt-1", Map.of("item-1", new BigDecimal("18")));
        assertEquals(new BigDecimal("-2"), session.getLines().get(0).getVarianceQuantity());

        assertThrows(SecurityException.class, () -> service.reconcileSession("FAC-1", "cnt-1", "counter-lead"));

        StockCountSession reconciled = service.reconcileSession("FAC-1", "cnt-1", "admin-1");
        assertEquals("RECONCILED", reconciled.getStatus());
        verify(ledgerService).recordMovement(eq("FAC-1"), eq("item-1"), eq("SKU-1"), eq("loc-1"), isNull(),
                eq(SupplyChainMovementType.ADJUSTMENT_OUT), eq(new BigDecimal("2")),
                any(), eq("STOCK_COUNT"), eq("cnt-1"), any(), eq("admin-1"), eq("ADMIN"), eq("CYCLE_COUNT_RECONCILIATION"));
    }
}

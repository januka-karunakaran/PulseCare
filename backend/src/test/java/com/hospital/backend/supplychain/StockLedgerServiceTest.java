package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.StockLedgerEntry;
import com.hospital.backend.repository.supplychain.StockLedgerRepository;
import com.hospital.backend.service.supplychain.StockBalanceService;
import com.hospital.backend.service.supplychain.StockLedgerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockLedgerServiceTest {

    @Mock
    private StockLedgerRepository ledgerRepository;
    @Mock
    private StockBalanceService balanceService;

    @InjectMocks
    private StockLedgerService ledgerService;

    @Test
    void preventsDuplicateMovementWhenIdempotencyKeyExists() {
        StockLedgerEntry existing = StockLedgerEntry.builder()
                .id("led-1").facilityId("FAC-1").idempotencyKey("REC-100").build();
        when(ledgerRepository.findByFacilityIdAndIdempotencyKey("FAC-1", "REC-100"))
                .thenReturn(Optional.of(existing));

        StockLedgerEntry result = ledgerService.recordMovement(
                "FAC-1", "item-1", "SKU-1", "loc-1", "batch-1",
                SupplyChainMovementType.RECEIPT, new BigDecimal("50"), new BigDecimal("100"),
                "GRN", "grn-1", "REC-100", "user-1", "ADMIN", "PO_RECEIPT");

        assertEquals("led-1", result.getId());
        verifyNoInteractions(balanceService);
    }

    @Test
    void recordsImmutableMovementAndCapturesDerivedBalance() {
        when(ledgerRepository.findByFacilityIdAndIdempotencyKey("FAC-1", "REC-101"))
                .thenReturn(Optional.empty());
        StockBalance updated = StockBalance.builder()
                .onHandQuantity(new BigDecimal("50"))
                .reservedQuantity(BigDecimal.ZERO)
                .availableQuantity(new BigDecimal("50"))
                .build();
        when(balanceService.applyDelta("FAC-1", "item-1", "loc-1", "SKU-1",
                new BigDecimal("50"), BigDecimal.ZERO, BigDecimal.ZERO)).thenReturn(updated);
        when(ledgerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        StockLedgerEntry saved = ledgerService.recordMovement(
                "FAC-1", "item-1", "SKU-1", "loc-1", "batch-1",
                SupplyChainMovementType.RECEIPT, new BigDecimal("50"), new BigDecimal("20.00"),
                "GRN", "grn-1", "REC-101", "user-1", "ADMIN", "PO_RECEIPT");

        assertEquals(new BigDecimal("50"), saved.getOnHandAfter());
        assertEquals(new BigDecimal("1000.00"), saved.getTotalCostLkr());
    }
}

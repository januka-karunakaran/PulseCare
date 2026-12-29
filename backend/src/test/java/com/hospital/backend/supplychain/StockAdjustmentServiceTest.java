package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.AdjustmentType;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockAdjustment;
import com.hospital.backend.repository.supplychain.StockAdjustmentRepository;
import com.hospital.backend.service.supplychain.StockAdjustmentService;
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
class StockAdjustmentServiceTest {

    @Mock
    private StockAdjustmentRepository adjustmentRepository;
    @Mock
    private StockLedgerService ledgerService;

    @InjectMocks
    private StockAdjustmentService service;

    @Test
    void enforcesEvidenceAndElevatedAdminApprovalForWriteOffs() {
        StockAdjustment noEvidence = StockAdjustment.builder()
                .locationId("loc-1").itemId("item-1").adjustmentType(AdjustmentType.WRITE_OFF)
                .quantity(new BigDecimal("5")).reasonCode("EXPIRED_DISPOSAL").build();
        assertThrows(IllegalArgumentException.class, () -> service.requestAdjustment("FAC-1", noEvidence, "ph-1"));

        StockAdjustment valid = StockAdjustment.builder()
                .locationId("loc-1").itemId("item-1").sku("SKU-1").adjustmentType(AdjustmentType.WRITE_OFF)
                .quantity(new BigDecimal("5")).reasonCode("EXPIRED_DISPOSAL")
                .supportingEvidenceRef("DISPOSAL-DOC-42").build();
        when(adjustmentRepository.save(any())).thenAnswer(inv -> {
            StockAdjustment a = inv.getArgument(0);
            if (a.getId() == null) a.setId("adj-1");
            return a;
        });

        StockAdjustment saved = service.requestAdjustment("FAC-1", valid, "ph-1");
        assertTrue(saved.isMaterialAdjustment());
        when(adjustmentRepository.findById("adj-1")).thenReturn(Optional.of(saved));

        assertThrows(SecurityException.class, () -> service.approveAdjustment("FAC-1", "adj-1", "ph-1", "ADMIN"));
        assertThrows(SecurityException.class, () -> service.approveAdjustment("FAC-1", "adj-1", "ph-2", "PHARMACIST"));

        StockAdjustment approved = service.approveAdjustment("FAC-1", "adj-1", "admin-1", "ADMIN");
        assertEquals("APPROVED", approved.getStatus());
        verify(ledgerService).recordMovement(eq("FAC-1"), eq("item-1"), eq("SKU-1"), eq("loc-1"),
                isNull(), eq(SupplyChainMovementType.WRITE_OFF), eq(new BigDecimal("5")),
                any(), eq("STOCK_ADJUSTMENT"), eq("adj-1"), any(), eq("admin-1"), eq("ADMIN"), eq("EXPIRED_DISPOSAL"));
    }
}

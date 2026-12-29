package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.StockTransferStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockTransfer;
import com.hospital.backend.repository.supplychain.StockTransferRepository;
import com.hospital.backend.service.supplychain.StockLedgerService;
import com.hospital.backend.service.supplychain.StockTransferService;
import com.hospital.backend.service.supplychain.SupplyChainBatchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockTransferServiceTest {

    @Mock
    private StockTransferRepository transferRepository;
    @Mock
    private StockLedgerService ledgerService;
    @Mock
    private SupplyChainBatchService batchService;

    @InjectMocks
    private StockTransferService service;

    @Test
    void executesFullTransferLifecycleAndLogsDiscrepancyWhenShortReceived() {
        StockTransfer req = StockTransfer.builder()
                .sourceLocationId("loc-central").destinationLocationId("loc-lab")
                .items(List.of(StockTransfer.TransferLine.builder()
                        .itemId("item-1").sku("LAB-01").requestedQuantity(new BigDecimal("10")).build()))
                .build();
        when(transferRepository.save(any())).thenAnswer(inv -> {
            StockTransfer t = inv.getArgument(0);
            if (t.getId() == null) t.setId("trf-1");
            return t;
        });

        StockTransfer created = service.requestTransfer("FAC-1", req, "tech-1");
        when(transferRepository.findById("trf-1")).thenReturn(Optional.of(created));

        assertThrows(SecurityException.class, () -> service.approveTransfer("FAC-1", "trf-1", "tech-1"));
        service.approveTransfer("FAC-1", "trf-1", "admin-1");
        service.dispatchTransfer("FAC-1", "trf-1", "wh-1", "ADMIN");
        assertEquals(StockTransferStatus.IN_TRANSIT, created.getStatus());

        StockTransfer received = service.confirmReceipt("FAC-1", "trf-1",
                List.of(StockTransfer.TransferLine.builder().receivedQuantity(new BigDecimal("9")).discrepancyNotes("1 broken").build()),
                "tech-1", "LAB_TECH");
        assertEquals(StockTransferStatus.DISCREPANCY_LOGGED, received.getStatus());
        verify(ledgerService).recordMovement(eq("FAC-1"), eq("item-1"), eq("LAB-01"), eq("loc-central"), isNull(),
                eq(SupplyChainMovementType.TRANSFER_OUT), eq(new BigDecimal("10")), any(), any(), any(), any(), any(), any(), any());
        verify(ledgerService).recordMovement(eq("FAC-1"), eq("item-1"), eq("LAB-01"), eq("loc-lab"), isNull(),
                eq(SupplyChainMovementType.TRANSFER_IN), eq(new BigDecimal("9")), any(), any(), any(), any(), any(), any(), any());
    }
}

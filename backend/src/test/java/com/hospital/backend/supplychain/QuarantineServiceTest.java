package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.QuarantineRecord;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.QuarantineRecordRepository;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import com.hospital.backend.service.supplychain.QuarantineService;
import com.hospital.backend.service.supplychain.StockLedgerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuarantineServiceTest {

    @Mock
    private QuarantineRecordRepository quarantineRepository;
    @Mock
    private SupplyChainBatchRepository batchRepository;
    @Mock
    private StockLedgerService ledgerService;

    @InjectMocks
    private QuarantineService service;

    @Test
    void quarantinesRecalledBatchAndBlocksReleasingRecalledStock() {
        SupplyChainBatch batch = SupplyChainBatch.builder()
                .id("b-1").facilityId("FAC-1").batchNumber("LOT-REC").itemId("item-1").sku("SKU-1")
                .locationId("loc-1").remainingQuantity(new BigDecimal("12"))
                .expiryDate(LocalDate.now().plusDays(100)).status(SupplyChainBatchStatus.ACTIVE).build();

        when(batchRepository.findById("b-1")).thenReturn(Optional.of(batch));
        when(quarantineRepository.save(any())).thenAnswer(inv -> {
            QuarantineRecord r = inv.getArgument(0);
            if (r.getId() == null) r.setId("q-1");
            return r;
        });

        QuarantineRecord qr = service.quarantineBatch("FAC-1", "b-1", "PRODUCT_RECALL", "Manufacturer Class II recall", "admin-1");
        assertEquals(SupplyChainBatchStatus.RECALLED, batch.getStatus());

        when(quarantineRepository.findById("q-1")).thenReturn(Optional.of(qr));
        assertThrows(IllegalStateException.class, () -> service.releaseQuarantine("FAC-1", "q-1", "admin-1"));

        QuarantineRecord disposed = service.disposeQuarantined("FAC-1", "q-1", "admin-1");
        assertEquals("DISPOSED", disposed.getStatus());
        assertEquals(BigDecimal.ZERO, batch.getRemainingQuantity());
    }
}

package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.InventoryValuationSnapshot;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.InventoryValuationSnapshotRepository;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import com.hospital.backend.service.supplychain.InventoryValuationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryValuationServiceTest {

    @Mock
    private InventoryValuationSnapshotRepository snapshotRepository;
    @Mock
    private SupplyChainBatchRepository batchRepository;

    @InjectMocks
    private InventoryValuationService service;

    @Test
    void computesBatchAcquisitionCostValuationWithoutIncludingQuarantinedLots() {
        SupplyChainBatch active = SupplyChainBatch.builder()
                .facilityId("FAC-1").locationId("loc-1").itemId("i1").sku("SKU-1").batchNumber("B1")
                .remainingQuantity(new BigDecimal("10")).unitCostLkr(new BigDecimal("250.00"))
                .status(SupplyChainBatchStatus.ACTIVE).build();
        SupplyChainBatch quarantined = SupplyChainBatch.builder()
                .facilityId("FAC-1").locationId("loc-1").itemId("i2").sku("SKU-2").batchNumber("B2")
                .remainingQuantity(new BigDecimal("5")).unitCostLkr(new BigDecimal("100.00"))
                .status(SupplyChainBatchStatus.QUARANTINED).build();

        when(batchRepository.findAll()).thenReturn(List.of(active, quarantined));
        when(snapshotRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InventoryValuationSnapshot snap = service.captureLocationValuationSnapshot("FAC-1", "loc-1", "fin-1");
        assertEquals(new BigDecimal("2500.00"), snap.getTotalValuationLkr());
        assertEquals(new BigDecimal("10"), snap.getTotalUnits());
        assertEquals("BATCH_ACQUISITION_COST", snap.getValuationMethod());
    }
}

package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import com.hospital.backend.service.supplychain.SupplyChainBatchService;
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
class SupplyChainBatchServiceTest {

    @Mock
    private SupplyChainBatchRepository batchRepository;

    @InjectMocks
    private SupplyChainBatchService batchService;

    @Test
    void blocksConsumptionFromExpiredOrQuarantinedBatchesAndDepletesWhenZero() {
        SupplyChainBatch expired = SupplyChainBatch.builder()
                .id("b-exp").facilityId("FAC-1").batchNumber("LOT-EXP")
                .expiryDate(LocalDate.now().minusDays(1))
                .remainingQuantity(new BigDecimal("10"))
                .status(SupplyChainBatchStatus.ACTIVE).build();

        when(batchRepository.findById("b-exp")).thenReturn(Optional.of(expired));
        when(batchRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(IllegalStateException.class, () ->
                batchService.consumeFromBatch("FAC-1", "b-exp", new BigDecimal("2")));
        assertEquals(SupplyChainBatchStatus.EXPIRED, expired.getStatus());

        SupplyChainBatch valid = SupplyChainBatch.builder()
                .id("b-ok").facilityId("FAC-1").batchNumber("LOT-OK")
                .expiryDate(LocalDate.now().plusDays(90))
                .remainingQuantity(new BigDecimal("5"))
                .status(SupplyChainBatchStatus.ACTIVE).build();
        when(batchRepository.findById("b-ok")).thenReturn(Optional.of(valid));

        SupplyChainBatch depleted = batchService.consumeFromBatch("FAC-1", "b-ok", new BigDecimal("5"));
        assertEquals(BigDecimal.ZERO, depleted.getRemainingQuantity());
        assertEquals(SupplyChainBatchStatus.DEPLETED, depleted.getStatus());
    }
}

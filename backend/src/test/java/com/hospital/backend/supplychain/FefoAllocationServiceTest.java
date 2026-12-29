package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import com.hospital.backend.service.supplychain.FefoAllocationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FefoAllocationServiceTest {

    @Mock
    private SupplyChainBatchRepository batchRepository;

    @InjectMocks
    private FefoAllocationService fefoService;

    @Test
    void allocatesEarliestValidExpiryFirstAndSkipsExpiredAndQuarantined() {
        LocalDate today = LocalDate.of(2026, 12, 28);
        SupplyChainBatch expired = SupplyChainBatch.builder()
                .id("b1").batchNumber("EXP-1").expiryDate(today.minusDays(2))
                .remainingQuantity(new BigDecimal("50")).status(SupplyChainBatchStatus.ACTIVE).build();
        SupplyChainBatch quarantined = SupplyChainBatch.builder()
                .id("b2").batchNumber("QUAR-1").expiryDate(today.plusDays(10))
                .remainingQuantity(new BigDecimal("50")).status(SupplyChainBatchStatus.QUARANTINED).build();
        SupplyChainBatch sooner = SupplyChainBatch.builder()
                .id("b3").batchNumber("SOON-1").expiryDate(today.plusDays(20))
                .remainingQuantity(new BigDecimal("4")).status(SupplyChainBatchStatus.ACTIVE).build();
        SupplyChainBatch later = SupplyChainBatch.builder()
                .id("b4").batchNumber("LATE-1").expiryDate(today.plusDays(90))
                .remainingQuantity(new BigDecimal("10")).status(SupplyChainBatchStatus.ACTIVE).build();

        when(batchRepository.findByFacilityIdAndItemIdAndLocationIdOrderByExpiryDateAsc("FAC-1", "item-1", "loc-1"))
                .thenReturn(List.of(expired, quarantined, sooner, later));

        var result = fefoService.suggestFefoAllocations("FAC-1", "item-1", "loc-1", new BigDecimal("7"), today);
        assertEquals(2, result.getAllocations().size());
        assertEquals("SOON-1", result.getAllocations().get(0).getBatchNumber());
        assertEquals(new BigDecimal("4"), result.getAllocations().get(0).getAllocatedQuantity());
        assertEquals("LATE-1", result.getAllocations().get(1).getBatchNumber());
        assertEquals(new BigDecimal("3"), result.getAllocations().get(1).getAllocatedQuantity());
        assertEquals(BigDecimal.ZERO, result.getShortfallQuantity());
    }
}

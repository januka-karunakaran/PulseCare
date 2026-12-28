package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LabTurnaroundSummaryDto;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisTurnaroundTimeServiceTest {

    @Mock
    private LabOrderRepository orderRepository;
    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabResultRepository resultRepository;

    @InjectMocks
    private LisTurnaroundTimeService service;

    @Test
    void calculateSummary_distinguishesMissingTimestampsFromZeroDuration() {
        Instant t0 = Instant.parse("2026-12-28T08:00:00Z");
        LabOrder completeOrder = LabOrder.builder()
                .id("ord-1").orderNumber("LAB-1").primaryDepartment(LisDepartment.HEMATOLOGY).orderedAt(t0).build();
        LabOrder incompleteOrder = LabOrder.builder()
                .id("ord-2").orderNumber("LAB-2").primaryDepartment(LisDepartment.HEMATOLOGY).orderedAt(t0).build();

        when(orderRepository.findAll()).thenReturn(List.of(completeOrder, incompleteOrder));
        when(specimenRepository.findByLabOrderId("ord-1")).thenReturn(List.of(
                LabSpecimen.builder().collectedAt(t0.plus(10, ChronoUnit.MINUTES))
                        .accessionedAt(t0.plus(20, ChronoUnit.MINUTES)).build()));
        when(resultRepository.findByLabOrderId("ord-1")).thenReturn(List.of(
                LabResult.builder().releasedAt(t0.plus(50, ChronoUnit.MINUTES)).build()));

        when(specimenRepository.findByLabOrderId("ord-2")).thenReturn(List.of());
        when(resultRepository.findByLabOrderId("ord-2")).thenReturn(List.of());

        LabTurnaroundSummaryDto summary = service.calculateSummary(LisDepartment.HEMATOLOGY, null, null);
        assertEquals(2, summary.getTotalOrdersEvaluated());
        assertEquals(1, summary.getOrdersWithCompleteTimestamps());
        assertEquals(1, summary.getOrdersWithMissingTimestamps());
        assertEquals(50.0, summary.getAverageTotalTatMinutes());
        assertNull(summary.getEntries().get(1).getTotalOrderToReleaseMinutes());
        assertEquals("INCOMPLETE_TIMESTAMPS", summary.getEntries().get(1).getDataCompleteness());
    }
}

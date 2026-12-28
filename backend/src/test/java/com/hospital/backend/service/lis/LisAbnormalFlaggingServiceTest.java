package com.hospital.backend.service.lis;

import com.hospital.backend.enums.LabResultInterpretation;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.lis.LabReferenceRangeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisAbnormalFlaggingServiceTest {

    @Mock
    private LabResultRepository resultRepository;
    @Mock
    private LabReferenceRangeRepository referenceRangeRepository;

    @InjectMocks
    private LisAbnormalFlaggingService service;

    @Test
    void evaluateFlags_marksHighAndPreservesMeasuredValue() {
        LabResult result = LabResult.builder()
                .id("res-1").numericValue(18.5).resultValue("18.5").appliedReferenceRangeId("rr-1").build();
        LabReferenceRange range = LabReferenceRange.builder()
                .id("rr-1").lowNormal(12.0).highNormal(15.5).build();
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(result));
        when(referenceRangeRepository.findById("rr-1")).thenReturn(Optional.of(range));
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> inv.getArgument(0));

        LabResult flagged = service.evaluateFlags("res-1");
        assertEquals("HIGH", flagged.getAbnormalFlag());
        assertEquals(LabResultInterpretation.ABNORMAL, flagged.getInterpretation());
        assertEquals(18.5, flagged.getNumericValue());
        assertNotNull(flagged.getClinicalDisclaimer());
    }

    @Test
    void evaluateFlags_marksUnassessedWhenRangeMissing() {
        LabResult result = LabResult.builder().id("res-1").numericValue(5.0).build();
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(result));
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> inv.getArgument(0));

        LabResult flagged = service.evaluateFlags("res-1");
        assertEquals("UNASSESSED", flagged.getAbnormalFlag());
        assertEquals(LabResultInterpretation.NOT_ASSESSED, flagged.getInterpretation());
    }
}

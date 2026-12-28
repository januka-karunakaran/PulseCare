package com.hospital.backend.service.lis;

import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.model.lis.LisDomainConstants;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.PatientRepository;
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
class LisResultEvaluationServiceTest {

    @Mock
    private LabResultRepository resultRepository;
    @Mock
    private PatientRepository patientRepository;
    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LisReferenceRangeService referenceRangeService;

    @InjectMocks
    private LisResultEvaluationService service;

    @Test
    void applyReferenceRange_preservesAppliedVersion() {
        LabResult result = LabResult.builder().id("res-1").patientId("pat-1").specimenId("spc-1").testCode("HGB").build();
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(result));
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(Patient.builder().id("pat-1").gender("FEMALE").age(30).build()));
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(LabSpecimen.builder().id("spc-1").specimenType("EDTA").build()));
        when(referenceRangeService.resolveActiveRange("HGB", "FEMALE", 10950, "EDTA", null))
                .thenReturn(Optional.of(LabReferenceRange.builder().id("rr-5").rangeVersion(3).displayText("12.0 - 15.5 g/dL").build()));
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> inv.getArgument(0));

        LabResult updated = service.applyReferenceRange("res-1");
        assertEquals("APPLIED", updated.getReferenceRangeStatus());
        assertEquals(3, updated.getAppliedReferenceRangeVersion());
        assertEquals("12.0 - 15.5 g/dL", updated.getReferenceRange());
    }

    @Test
    void applyReferenceRange_marksUnavailableWhenNoApprovedRangeExists() {
        LabResult result = LabResult.builder().id("res-1").patientId("pat-1").testCode("RARE").build();
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(result));
        when(patientRepository.findById("pat-1")).thenReturn(Optional.empty());
        when(referenceRangeService.resolveActiveRange("RARE", null, null, null, null)).thenReturn(Optional.empty());
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> inv.getArgument(0));

        LabResult updated = service.applyReferenceRange("res-1");
        assertEquals(LisDomainConstants.UNAVAILABLE_REFERENCE_RANGE, updated.getReferenceRangeStatus());
        assertNull(updated.getAppliedReferenceRangeVersion());
    }
}

package com.hospital.backend.service.interop;

import com.hospital.backend.model.Patient;
import com.hospital.backend.model.interop.ExternalReconciliationConflict;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.ExternalReconciliationConflictRepository;
import com.hospital.backend.security.AuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataReconciliationServiceTest {

    @Mock private PatientRepository patientRepository;
    @Mock private ExternalReconciliationConflictRepository conflictRepository;
    @Mock private AuthorizationService authz;

    @InjectMocks
    private DataReconciliationService service;

    @Test
    void detectPatientDemographicsConflicts_flagsMismatchWithoutOverwritingPatient() {
        Patient patient = Patient.builder().id("pat-1").fullName("Kamal Perera").gender("MALE").build();
        when(patientRepository.findById("pat-1")).thenReturn(Optional.of(patient));
        when(conflictRepository.save(any(ExternalReconciliationConflict.class))).thenAnswer(inv -> inv.getArgument(0));

        List<ExternalReconciliationConflict> conflicts = service.detectPatientDemographicsConflicts(
                "pat-1", "ORG-1", Map.of("fullName", "Kamal Silva", "gender", "MALE"));

        assertEquals(1, conflicts.size());
        assertEquals("PENDING_REVIEW", conflicts.get(0).getStatus());
        assertEquals("Kamal Perera", patient.getFullName());
    }
}

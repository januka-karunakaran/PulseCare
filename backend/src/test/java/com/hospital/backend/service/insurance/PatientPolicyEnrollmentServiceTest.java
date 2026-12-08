package com.hospital.backend.service.insurance;

import com.hospital.backend.repository.insurance.PatientPolicyEnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PatientPolicyEnrollmentServiceTest {
    @Mock
    private PatientPolicyEnrollmentRepository enrollmentRepository;

    @InjectMocks
    private PatientPolicyEnrollmentService service;

    @Test
    void blocksCrossPatientPolicyAccess() {
        assertThrows(SecurityException.class, () -> service.getForPatient("PAT-1", "PAT-2", false));
    }
}

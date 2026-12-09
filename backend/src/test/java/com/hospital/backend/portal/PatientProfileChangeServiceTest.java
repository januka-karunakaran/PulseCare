package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.repository.portal.PatientProfileChangeRequestRepository;
import com.hospital.backend.service.portal.PatientProfileChangeService;
import org.junit.jupiter.api.Test;

class PatientProfileChangeServiceTest {

    @Test
    void blocksClinicalOrIdentityFieldEdits() {
        PatientProfileChangeRequestRepository repo = mock(PatientProfileChangeRequestRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PatientProfileChangeService service = new PatientProfileChangeService(repo);

        assertThrows(SecurityException.class, () -> service.submitRequest("pat-1", "DIAGNOSIS", "Asthma"));
        assertThrows(SecurityException.class, () -> service.submitRequest("pat-1", "NIC_NUMBER", "999999999V"));
        assertEquals("PENDING_STAFF_REVIEW",
                service.submitRequest("pat-1", "ADDRESS", "Colombo 07").getStatus());
    }
}

package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.TelehealthClinicianCredential;
import com.hospital.backend.repository.portal.TelehealthClinicianCredentialRepository;
import com.hospital.backend.service.portal.TelehealthClinicianService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TelehealthClinicianServiceTest {

    @Test
    void blocksUnverifiedClinician() {
        TelehealthClinicianCredentialRepository repo = mock(TelehealthClinicianCredentialRepository.class);
        TelehealthClinicianService service = new TelehealthClinicianService(repo);

        TelehealthClinicianCredential cred = TelehealthClinicianCredential.builder()
                .clinicianId("doc-1")
                .registrationBody("SLMC")
                .build();
        when(repo.findByClinicianId("doc-1")).thenReturn(Optional.of(cred));
        assertThrows(SecurityException.class, () -> service.requireVerifiedClinician("doc-1"));

        cred.setVerificationStatus("VERIFIED");
        assertDoesNotThrow(() -> service.requireVerifiedClinician("doc-1"));
    }
}

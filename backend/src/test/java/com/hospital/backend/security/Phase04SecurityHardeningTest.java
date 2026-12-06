package com.hospital.backend.security;

import com.hospital.backend.model.SurgicalCase;
import com.hospital.backend.repository.SurgicalCaseRepository;
import com.hospital.backend.service.impl.SurgicalCaseServiceImpl;
import com.hospital.backend.util.PhiRedactionUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Phase04SecurityHardeningTest {

    @Mock
    private SurgicalCaseRepository surgicalCaseRepository;

    @InjectMocks
    private SurgicalCaseServiceImpl surgicalCaseService;

    @Test
    void patientCannotAccessAnotherPatientsSurgicalCase() {
        SurgicalCase sc = SurgicalCase.builder().id("c1").patientId("patient-1").build();
        when(surgicalCaseRepository.findById("c1")).thenReturn(Optional.of(sc));

        assertThrows(AccessDeniedException.class,
                () -> surgicalCaseService.getCaseForActor("c1", "patient-2", false));
    }

    @Test
    void phiRedactionMasksSensitiveIdentifiers() {
        String redacted = PhiRedactionUtil.redact("Contact patient@hospital.org or +94771234567");
        assertFalse(redacted.contains("patient@hospital.org"));
    }
}

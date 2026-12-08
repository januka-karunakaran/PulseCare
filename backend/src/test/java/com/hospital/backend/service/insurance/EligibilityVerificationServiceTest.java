package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.EligibilityVerificationEvidence;
import com.hospital.backend.repository.insurance.EligibilityVerificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EligibilityVerificationServiceTest {
    @Mock
    private EligibilityVerificationRepository repository;

    @InjectMocks
    private EligibilityVerificationService service;

    @Test
    void neverMarksVerifiedWithoutPayerProof() {
        EligibilityVerificationEvidence ev = new EligibilityVerificationEvidence();
        ev.setStatus("VERIFIED");
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("UNKNOWN", service.recordEvidence(ev).getStatus());
    }
}

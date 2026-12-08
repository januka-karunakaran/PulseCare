package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimSubmissionPackageServiceTest {
    @Mock
    private InsuranceClaimRepository claimRepository;

    @InjectMocks
    private ClaimSubmissionPackageService service;

    @Test
    void marksExportedForManualSubmission() {
        InsuranceClaim c = new InsuranceClaim();
        c.setClaimNumber("CLM-1");
        c.setStatus("READY_FOR_SUBMISSION");
        when(claimRepository.findByClaimNumber("CLM-1")).thenReturn(Optional.of(c));
        when(claimRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("EXPORTED_FOR_MANUAL_SUBMISSION", service.exportForManualSubmission("CLM-1").getStatus());
    }
}

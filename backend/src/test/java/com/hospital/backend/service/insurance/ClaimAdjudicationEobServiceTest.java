package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimAdjudicationEob;
import com.hospital.backend.repository.insurance.ClaimAdjudicationEobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ClaimAdjudicationEobServiceTest {
    @Mock
    private ClaimAdjudicationEobRepository eobRepository;

    @InjectMocks
    private ClaimAdjudicationEobService service;

    @Test
    void requiresPayerSourceRef() {
        ClaimAdjudicationEob eob = new ClaimAdjudicationEob();
        eob.setClaimNumber("CLM-1");
        assertThrows(IllegalArgumentException.class, () -> service.recordEob(eob));
    }
}

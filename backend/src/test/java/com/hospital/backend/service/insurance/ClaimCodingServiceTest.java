package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimServiceLine;
import com.hospital.backend.repository.insurance.ClaimServiceLineRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ClaimCodingServiceTest {
    @Mock
    private ClaimServiceLineRepository lineRepository;

    @InjectMocks
    private ClaimCodingService service;

    @Test
    void requiresManualCoderAttestation() {
        ClaimServiceLine line = new ClaimServiceLine();
        line.setClaimNumber("CLM-1");
        assertThrows(IllegalStateException.class, () -> service.addLine(line));
    }
}

package com.hospital.backend.service.insurance;

import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PayerAcknowledgmentServiceTest {
    @Mock
    private InsuranceClaimRepository claimRepository;

    @InjectMocks
    private PayerAcknowledgmentService service;

    @Test
    void requiresPayerAckReference() {
        assertThrows(IllegalArgumentException.class,
            () -> service.recordAcknowledgment("CLM-1", ""));
    }
}

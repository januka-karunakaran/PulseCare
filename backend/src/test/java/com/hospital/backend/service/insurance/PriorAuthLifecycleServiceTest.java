package com.hospital.backend.service.insurance;

import com.hospital.backend.repository.insurance.PriorAuthorizationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PriorAuthLifecycleServiceTest {
    @Mock
    private PriorAuthorizationRepository repository;

    @InjectMocks
    private PriorAuthLifecycleService service;

    @Test
    void blocksApprovalWithoutExternalPayerEvidence() {
        assertThrows(IllegalStateException.class,
            () -> service.approveByPayer("PA-1", "", "STAFF-1"));
    }
}

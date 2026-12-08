package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimAdjustmentWriteOff;
import com.hospital.backend.repository.insurance.ClaimAdjustmentWriteOffRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ClaimAdjustmentWriteOffServiceTest {
    @Mock
    private ClaimAdjustmentWriteOffRepository repository;

    @InjectMocks
    private ClaimAdjustmentWriteOffService service;

    @Test
    void enforcesMakerCheckerOnWriteOff() {
        ClaimAdjustmentWriteOff adj = new ClaimAdjustmentWriteOff();
        adj.setRequestedBy("FIN-1");
        adj.setApprovedBy("FIN-1");
        assertThrows(SecurityException.class, () -> service.apply(adj));
    }
}

package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimDenialAppeal;
import com.hospital.backend.repository.insurance.ClaimDenialAppealRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimDenialAppealServiceTest {
    @Mock
    private ClaimDenialAppealRepository appealRepository;

    @InjectMocks
    private ClaimDenialAppealService service;

    @Test
    void preventsDuplicateAppealForSameClaim() {
        when(appealRepository.findByClaimNumber("CLM-1")).thenReturn(Optional.of(new ClaimDenialAppeal()));
        ClaimDenialAppeal a = new ClaimDenialAppeal();
        a.setClaimNumber("CLM-1");
        assertThrows(IllegalStateException.class, () -> service.openAppeal(a));
    }
}

package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodScreeningEvidence;
import com.hospital.backend.repository.bloodbank.BloodScreeningEvidenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodScreeningServiceTest {
    @Mock
    private BloodScreeningEvidenceRepository screeningRepository;

    @InjectMocks
    private BloodScreeningService service;

    @Test
    void failClosedForAbsentOrReactiveScreening() {
        when(screeningRepository.findByUnitBarcode("U-MISSING")).thenReturn(Optional.empty());
        assertFalse(service.isReleaseEligible("U-MISSING"));

        BloodScreeningEvidence reactive = new BloodScreeningEvidence();
        reactive.setUnitBarcode("U-REACTIVE");
        reactive.setScreeningStatus("REACTIVE_BLOCKED");
        reactive.setVerifiedBy("TECH-1");
        when(screeningRepository.findByUnitBarcode("U-REACTIVE")).thenReturn(Optional.of(reactive));
        assertFalse(service.isReleaseEligible("U-REACTIVE"));

        BloodScreeningEvidence clean = new BloodScreeningEvidence();
        clean.setUnitBarcode("U-CLEAN");
        clean.setScreeningStatus("NEGATIVE_VERIFIED");
        clean.setVerifiedBy("TECH-1");
        when(screeningRepository.findByUnitBarcode("U-CLEAN")).thenReturn(Optional.of(clean));
        assertTrue(service.isReleaseEligible("U-CLEAN"));
    }
}

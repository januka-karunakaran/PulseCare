package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.CrossmatchAttestation;
import com.hospital.backend.repository.bloodbank.CrossmatchAttestationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrossmatchAttestationServiceTest {
    @Mock
    private CrossmatchAttestationRepository attestationRepository;
    @Mock
    private PretransfusionImmunohematologyService immunohematologyService;

    @InjectMocks
    private CrossmatchAttestationService service;

    @Test
    void blocksCrossmatchWhenSpecimenNotCleared() {
        CrossmatchAttestation att = new CrossmatchAttestation();
        att.setSpecimenId("SPEC-1");
        att.setAttestedBy("TECH-1");
        when(immunohematologyService.isClearedForCrossmatch("SPEC-1")).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> service.recordAttestation(att));
    }
}

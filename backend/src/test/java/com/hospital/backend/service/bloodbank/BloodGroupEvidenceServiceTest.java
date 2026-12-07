package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodGroupEvidence;
import com.hospital.backend.repository.bloodbank.BloodGroupEvidenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodGroupEvidenceServiceTest {
    @Mock
    private BloodGroupEvidenceRepository evidenceRepository;

    @InjectMocks
    private BloodGroupEvidenceService service;

    @Test
    void forcesUnverifiedWithoutSignature() {
        BloodGroupEvidence ev = new BloodGroupEvidence();
        ev.setUnitBarcode("U-1");
        ev.setEvidenceStatus("VERIFIED_BY_AUTHORIZED_USER");
        when(evidenceRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        BloodGroupEvidence saved = service.recordEvidence(ev);
        assertEquals("UNVERIFIED", saved.getEvidenceStatus());
    }
}

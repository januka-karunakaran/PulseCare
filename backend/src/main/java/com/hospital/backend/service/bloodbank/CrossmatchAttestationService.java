package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.CrossmatchAttestation;
import com.hospital.backend.repository.bloodbank.CrossmatchAttestationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CrossmatchAttestationService {
    private final CrossmatchAttestationRepository attestationRepository;
    private final PretransfusionImmunohematologyService immunohematologyService;

    public CrossmatchAttestation recordAttestation(CrossmatchAttestation attestation) {
        if (attestation.getAttestedBy() == null || attestation.getAttestedBy().isBlank()) {
            throw new IllegalArgumentException("Human verifier signature is required for crossmatch attestation");
        }
        if (!immunohematologyService.isClearedForCrossmatch(attestation.getSpecimenId())) {
            throw new IllegalStateException("Specimen not cleared for crossmatch: " + attestation.getSpecimenId());
        }
        attestation.setAttestationStatus("VERIFIED_HUMAN_ATTESTATION");
        return attestationRepository.save(attestation);
    }
}

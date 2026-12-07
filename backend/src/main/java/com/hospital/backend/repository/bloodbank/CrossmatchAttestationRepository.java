package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.CrossmatchAttestation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CrossmatchAttestationRepository extends MongoRepository<CrossmatchAttestation, String> {
    Optional<CrossmatchAttestation> findTopByPatientIdAndUnitBarcodeOrderByAttestedAtUtcDesc(String patientId, String unitBarcode);
}

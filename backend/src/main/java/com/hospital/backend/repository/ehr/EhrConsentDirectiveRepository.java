package com.hospital.backend.repository.ehr;

import com.hospital.backend.model.ehr.EhrConsentDirective;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EhrConsentDirectiveRepository extends MongoRepository<EhrConsentDirective, String> {
    Optional<EhrConsentDirective> findTopByPatientIdAndPurposeOrderByUpdatedAtUtcDesc(String patientId, String purpose);
}

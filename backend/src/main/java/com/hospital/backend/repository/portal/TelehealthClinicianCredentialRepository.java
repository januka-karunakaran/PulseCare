package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.TelehealthClinicianCredential;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TelehealthClinicianCredentialRepository extends MongoRepository<TelehealthClinicianCredential, String> {
    Optional<TelehealthClinicianCredential> findByClinicianId(String clinicianId);
}

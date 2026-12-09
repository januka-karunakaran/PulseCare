package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalContactPreference;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalContactPreferenceRepository extends MongoRepository<PortalContactPreference, String> {
    Optional<PortalContactPreference> findByPatientId(String patientId);
}

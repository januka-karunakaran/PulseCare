package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PatientPortalAccountLink;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PatientPortalAccountLinkRepository extends MongoRepository<PatientPortalAccountLink, String> {
    Optional<PatientPortalAccountLink> findByPrincipalIdAndFacilityId(String principalId, String facilityId);
    Optional<PatientPortalAccountLink> findByPatientIdAndFacilityId(String patientId, String facilityId);
}

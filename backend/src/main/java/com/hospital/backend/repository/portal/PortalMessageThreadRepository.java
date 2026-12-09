package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalMessageThread;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalMessageThreadRepository extends MongoRepository<PortalMessageThread, String> {
    List<PortalMessageThread> findByPatientIdAndFacilityId(String patientId, String facilityId);
}

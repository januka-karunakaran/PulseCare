package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalServiceRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalServiceRequestRepository extends MongoRepository<PortalServiceRequest, String> {
}

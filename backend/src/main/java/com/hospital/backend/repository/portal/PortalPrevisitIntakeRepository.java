package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalPrevisitIntake;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalPrevisitIntakeRepository extends MongoRepository<PortalPrevisitIntake, String> {
}

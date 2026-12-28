package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.ExternalSystemRegistration;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ExternalSystemRegistrationRepository extends MongoRepository<ExternalSystemRegistration, String> {
    Optional<ExternalSystemRegistration> findBySystemCode(String systemCode);
    boolean existsBySystemCode(String systemCode);
    List<ExternalSystemRegistration> findByOrganizationId(String organizationId);
}

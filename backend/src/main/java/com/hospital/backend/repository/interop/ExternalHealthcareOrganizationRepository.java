package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.ExternalHealthcareOrganization;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ExternalHealthcareOrganizationRepository extends MongoRepository<ExternalHealthcareOrganization, String> {
    Optional<ExternalHealthcareOrganization> findByOrganizationCode(String organizationCode);
    boolean existsByOrganizationCode(String organizationCode);
}

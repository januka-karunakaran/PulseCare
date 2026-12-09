package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalProxyDelegation;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalProxyDelegationRepository extends MongoRepository<PortalProxyDelegation, String> {
    Optional<PortalProxyDelegation> findByProxyPrincipalIdAndPatientId(String proxyPrincipalId, String patientId);
}

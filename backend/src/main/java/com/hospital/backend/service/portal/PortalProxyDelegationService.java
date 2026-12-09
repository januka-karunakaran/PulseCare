package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalProxyDelegation;
import com.hospital.backend.repository.portal.PortalProxyDelegationRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalProxyDelegationService {

    private final PortalProxyDelegationRepository delegationRepository;

    public void requireActiveProxyScope(String proxyPrincipalId, String patientId, String requiredScope, Instant now) {
        PortalProxyDelegation delegation = delegationRepository
                .findByProxyPrincipalIdAndPatientId(proxyPrincipalId, patientId)
                .orElseThrow(() -> new SecurityException("No proxy delegation found"));

        if (!"ACTIVE".equals(delegation.getStatus()) || delegation.getRevokedAt() != null) {
            throw new SecurityException("Proxy delegation is not active");
        }
        if (delegation.getExpiresAt() != null && delegation.getExpiresAt().isBefore(now)) {
            throw new SecurityException("Proxy delegation expired");
        }
        if (delegation.getLegalEvidenceRef() == null || delegation.getLegalEvidenceRef().isBlank()) {
            throw new SecurityException("Missing verified legal/guardian evidence");
        }
        if (delegation.getScopes() == null || !delegation.getScopes().contains(requiredScope)) {
            throw new SecurityException("Proxy delegation lacks required scope: " + requiredScope);
        }
    }

    public PortalProxyDelegation revoke(String delegationId) {
        PortalProxyDelegation delegation = delegationRepository.findById(delegationId)
                .orElseThrow(() -> new IllegalArgumentException("Delegation not found"));
        delegation.setStatus("REVOKED");
        delegation.setRevokedAt(Instant.now());
        return delegationRepository.save(delegation);
    }
}

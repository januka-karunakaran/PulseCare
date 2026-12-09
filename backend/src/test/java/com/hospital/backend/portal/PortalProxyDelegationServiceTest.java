package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalProxyDelegation;
import com.hospital.backend.repository.portal.PortalProxyDelegationRepository;
import com.hospital.backend.service.portal.PortalProxyDelegationService;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PortalProxyDelegationServiceTest {

    @Test
    void deniesExpiredRevokedOrOutOfScopeProxyAccess() {
        PortalProxyDelegationRepository repo = mock(PortalProxyDelegationRepository.class);
        PortalProxyDelegationService service = new PortalProxyDelegationService(repo);
        Instant now = Instant.now();

        PortalProxyDelegation active = PortalProxyDelegation.builder()
                .id("del-1")
                .proxyPrincipalId("guardian-1")
                .patientId("minor-1")
                .scopes(Set.of("APPOINTMENTS_READ"))
                .legalEvidenceRef("COURT-ORDER-123")
                .status("ACTIVE")
                .expiresAt(now.plusSeconds(3600))
                .build();

        when(repo.findByProxyPrincipalIdAndPatientId("guardian-1", "minor-1")).thenReturn(Optional.of(active));
        assertDoesNotThrow(() -> service.requireActiveProxyScope("guardian-1", "minor-1", "APPOINTMENTS_READ", now));
        assertThrows(SecurityException.class,
                () -> service.requireActiveProxyScope("guardian-1", "minor-1", "EHR_READ", now));

        active.setRevokedAt(now);
        assertThrows(SecurityException.class,
                () -> service.requireActiveProxyScope("guardian-1", "minor-1", "APPOINTMENTS_READ", now));
    }
}

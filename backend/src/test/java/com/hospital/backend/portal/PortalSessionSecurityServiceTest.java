package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalSessionRecord;
import com.hospital.backend.repository.portal.PortalSessionRecordRepository;
import com.hospital.backend.service.portal.PortalSessionSecurityService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PortalSessionSecurityServiceTest {

    @Test
    void enforcesThrottlingStepUpAndOwnershipOnRevocation() {
        PortalSessionRecordRepository repo = mock(PortalSessionRecordRepository.class);
        PortalSessionSecurityService service = new PortalSessionSecurityService(repo);

        for (int i = 0; i < 5; i++) {
            service.recordFailedLogin("user-1");
        }
        assertThrows(SecurityException.class, () -> service.recordFailedLogin("user-1"));

        PortalSessionRecord session = PortalSessionRecord.builder()
                .id("sess-1")
                .principalId("user-1")
                .revoked(false)
                .lastStepUpAt(Instant.now().minusSeconds(1200))
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        assertThrows(SecurityException.class, () -> service.requireRecentStepUp(session, Instant.now()));
        when(repo.findById("sess-1")).thenReturn(Optional.of(session));
        assertThrows(SecurityException.class, () -> service.revokeSession("user-2", "sess-1"));

        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        assertTrue(service.revokeSession("user-1", "sess-1").isRevoked());
    }
}

package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalSessionRecord;
import com.hospital.backend.repository.portal.PortalSessionRecordRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalSessionSecurityService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private final PortalSessionRecordRepository sessionRepository;
    private final Map<String, AtomicInteger> failedAttempts = new ConcurrentHashMap<>();

    public void recordFailedLogin(String principalId) {
        int count = failedAttempts.computeIfAbsent(principalId, k -> new AtomicInteger(0)).incrementAndGet();
        if (count > MAX_FAILED_ATTEMPTS) {
            throw new SecurityException("Account temporarily throttled due to failed login attempts");
        }
    }

    public void resetFailedLogins(String principalId) {
        failedAttempts.remove(principalId);
    }

    public List<PortalSessionRecord> listActiveSessions(String principalId) {
        return sessionRepository.findByPrincipalIdAndRevokedFalse(principalId);
    }

    public PortalSessionRecord revokeSession(String principalId, String sessionId) {
        PortalSessionRecord session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        if (!session.getPrincipalId().equals(principalId)) {
            throw new SecurityException("Cannot revoke another principal's session");
        }
        session.setRevoked(true);
        return sessionRepository.save(session);
    }

    public void requireRecentStepUp(PortalSessionRecord session, Instant now) {
        if (session.isRevoked() || session.getExpiresAt().isBefore(now)) {
            throw new SecurityException("Session expired or revoked");
        }
        if (session.getLastStepUpAt() == null
                || Duration.between(session.getLastStepUpAt(), now).toMinutes() > 15) {
            throw new SecurityException("Step-up reauthentication required for sensitive action");
        }
    }
}

package com.hospital.backend.service.interop;

import com.hospital.backend.enums.interop.InteropIntegrationStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.interop.ExternalSystemRegistration;
import com.hospital.backend.repository.interop.ExternalSystemRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class InteropRequestSecurityService {

    public static final int MAX_PAYLOAD_BYTES = 512 * 1024;
    private static final int MAX_REQUESTS_PER_MINUTE = 120;

    private final ExternalSystemRegistrationRepository systemRepository;
    private final Map<String, Deque<Instant>> requestWindows = new ConcurrentHashMap<>();

    public void validatePayloadSize(String rawPayload) {
        if (rawPayload != null && rawPayload.getBytes(StandardCharsets.UTF_8).length > MAX_PAYLOAD_BYTES) {
            throw new BadRequestException("Integration payload exceeds maximum allowed size of " + MAX_PAYLOAD_BYTES + " bytes");
        }
    }

    public void enforceRateLimit(String systemCode) {
        String key = systemCode != null ? systemCode.trim().toUpperCase() : "UNKNOWN";
        Instant cutoff = Instant.now().minusSeconds(60);
        Deque<Instant> window = requestWindows.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (window) {
            while (!window.isEmpty() && window.peekFirst().isBefore(cutoff)) {
                window.pollFirst();
            }
            if (window.size() >= MAX_REQUESTS_PER_MINUTE) {
                throw new BadRequestException("Rate limit exceeded for external system: " + key);
            }
            window.addLast(Instant.now());
        }
    }

    public ExternalSystemRegistration authenticateExternalSystem(String systemCode, String presentedSecret) {
        ExternalSystemRegistration system = systemRepository.findBySystemCode(systemCode.trim().toUpperCase())
                .orElseThrow(() -> new AccessDeniedException("Unknown external system"));
        if (system.getStatus() != InteropIntegrationStatus.ACTIVE) {
            throw new AccessDeniedException("External system is not ACTIVE: " + system.getStatus());
        }
        if (system.getCredentialHash() == null || presentedSecret == null
                || !MessageDigest.isEqual(
                system.getCredentialHash().getBytes(StandardCharsets.UTF_8),
                sha256Hex(presentedSecret).getBytes(StandardCharsets.UTF_8))) {
            throw new AccessDeniedException("Invalid external system credentials");
        }
        return system;
    }

    public static String sha256Hex(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}

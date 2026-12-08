package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class EhrUploadValidationService {
    private static final Set<String> ALLOWED_MIME = Set.of("application/pdf", "image/png", "image/jpeg");
    private static final long MAX_BYTES = 10L * 1024 * 1024;

    public void validateUpload(String filename, String mimeType, long sizeBytes, boolean scannerAvailable) {
        if (!scannerAvailable) {
            throw new IllegalStateException("Malware scanner unavailable: fail-closed upload rejection");
        }
        if (filename == null || filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new SecurityException("Invalid filename / path traversal blocked");
        }
        if (!ALLOWED_MIME.contains(mimeType)) {
            throw new IllegalArgumentException("Disallowed MIME type: " + mimeType);
        }
        if (sizeBytes <= 0 || sizeBytes > MAX_BYTES) {
            throw new IllegalArgumentException("File size out of bounds");
        }
    }
}

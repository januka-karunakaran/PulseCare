package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PatientProfileChangeRequest;
import com.hospital.backend.repository.portal.PatientProfileChangeRequestRepository;
import java.time.Instant;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientProfileChangeService {

    private static final Set<String> ALLOWED_SELF_SERVICE_FIELDS =
            Set.of("ADDRESS", "EMERGENCY_CONTACT", "PREFERRED_LANGUAGE");

    private final PatientProfileChangeRequestRepository repository;

    public PatientProfileChangeRequest submitRequest(String patientId, String fieldName, String requestedValue) {
        if (fieldName == null || !ALLOWED_SELF_SERVICE_FIELDS.contains(fieldName.toUpperCase())) {
            throw new SecurityException("Field is not editable via patient self-service: " + fieldName);
        }
        PatientProfileChangeRequest req = PatientProfileChangeRequest.builder()
                .patientId(patientId)
                .fieldName(fieldName.toUpperCase())
                .requestedValue(requestedValue)
                .status("PENDING_STAFF_REVIEW")
                .createdAt(Instant.now())
                .build();
        return repository.save(req);
    }
}

package com.hospital.backend.service.interop;

import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.PatientExternalIdentifier;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.PatientExternalIdentifierRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientIdentifierService {

    private final PatientExternalIdentifierRepository identifierRepository;
    private final PatientRepository patientRepository;
    private final AuthorizationService authz;

    public PatientExternalIdentifier registerIdentifier(
            String patientId,
            String system,
            String value,
            String type,
            String assigningAuthority,
            String sourceOrganizationId
    ) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found: " + patientId);
        }
        String normSystem = system.trim();
        String normValue = value.trim();
        Optional<PatientExternalIdentifier> existing =
                identifierRepository.findByIdentifierSystemAndIdentifierValue(normSystem, normValue);
        if (existing.isPresent()) {
            if (!patientId.equals(existing.get().getPatientId())) {
                throw new BadRequestException("Identifier already bound to a different patient");
            }
            return existing.get();
        }
        User actor = authz.getCurrentUser();
        return identifierRepository.save(PatientExternalIdentifier.builder()
                .patientId(patientId)
                .identifierSystem(normSystem)
                .identifierValue(normValue)
                .identifierType(type != null ? type.trim().toUpperCase() : "MRN")
                .assigningAuthority(assigningAuthority)
                .sourceOrganizationId(sourceOrganizationId)
                .active(true)
                .recordedByUserId(actor.getId())
                .recordedAt(Instant.now())
                .build());
    }

    public List<PatientExternalIdentifier> getPatientIdentifiers(String patientId) {
        return identifierRepository.findByPatientId(patientId);
    }
}

package com.hospital.backend.service.impl;

import com.hospital.backend.enums.EdVisitStatus;
import com.hospital.backend.model.EdVisit;
import com.hospital.backend.repository.EdVisitRepository;
import com.hospital.backend.service.EdVisitService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EdVisitServiceImpl implements EdVisitService {

    private final EdVisitRepository repository;

    private static final Set<EdVisitStatus> TERMINAL_STATES = EnumSet.of(
            EdVisitStatus.DISCHARGED, EdVisitStatus.ADMITTED, EdVisitStatus.TRANSFERRED,
            EdVisitStatus.LEFT_BEFORE_COMPLETION, EdVisitStatus.CANCELLED
    );

    @Override
    public EdVisit createVisit(String siteId, String patientId, String encounterId, String arrivalSource, String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        EdVisit visit = EdVisit.builder()
                .visitNumber("ED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .idempotencyKey(idempotencyKey)
                .siteId(siteId)
                .patientId(patientId)
                .encounterId(encounterId)
                .arrivalSource(arrivalSource)
                .status(EdVisitStatus.AWAITING_TRIAGE)
                .build();
        return repository.save(visit);
    }

    @Override
    public EdVisit transitionStatus(String visitId, EdVisitStatus targetStatus) {
        EdVisit visit = repository.findById(visitId)
                .orElseThrow(() -> new IllegalArgumentException("ED visit not found: " + visitId));
        if (TERMINAL_STATES.contains(visit.getStatus())) {
            throw new IllegalStateException("Cannot transition from terminal ED state: " + visit.getStatus());
        }
        visit.setStatus(targetStatus);
        return repository.save(visit);
    }

    @Override
    public EdVisit getVisitForActor(String visitId, String actorId, boolean isStaffOrAdmin) {
        EdVisit visit = repository.findById(visitId)
                .orElseThrow(() -> new IllegalArgumentException("ED visit not found: " + visitId));
        if (!isStaffOrAdmin && !visit.getPatientId().equals(actorId)) {
            throw new AccessDeniedException("Access denied to ED visit");
        }
        return visit;
    }
}

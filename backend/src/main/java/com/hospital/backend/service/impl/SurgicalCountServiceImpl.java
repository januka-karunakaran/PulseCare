package com.hospital.backend.service.impl;

import com.hospital.backend.model.SurgicalCountRecord;
import com.hospital.backend.repository.SurgicalCountRepository;
import com.hospital.backend.service.SurgicalCountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SurgicalCountServiceImpl implements SurgicalCountService {

    private final SurgicalCountRepository repository;

    @Override
    public SurgicalCountRecord recordCount(String caseId, String phase, String category, int expected, int actual, String witnessId, String actorId) {
        if (expected < 0 || actual < 0) {
            throw new IllegalArgumentException("Counts cannot be negative");
        }
        boolean discrepancy = expected != actual;
        SurgicalCountRecord rec = SurgicalCountRecord.builder()
                .caseId(caseId)
                .phase(phase)
                .category(category)
                .expectedCount(expected)
                .actualCount(actual)
                .discrepancy(discrepancy)
                .resolved(!discrepancy)
                .countedBy(actorId)
                .witnessedBy(witnessId)
                .recordedAt(Instant.now())
                .build();
        return repository.save(rec);
    }

    @Override
    public SurgicalCountRecord resolveDiscrepancy(String recordId, String resolutionNote, String actorId) {
        SurgicalCountRecord rec = repository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Count record not found: " + recordId));
        if (resolutionNote == null || resolutionNote.isBlank()) {
            throw new IllegalArgumentException("Resolution note is required");
        }
        rec.setResolved(true);
        rec.setResolutionNote(resolutionNote + " (resolved by " + actorId + ")");
        return repository.save(rec);
    }

    @Override
    public boolean hasUnresolvedDiscrepancy(String caseId) {
        return repository.existsByCaseIdAndDiscrepancyTrueAndResolvedFalse(caseId);
    }
}

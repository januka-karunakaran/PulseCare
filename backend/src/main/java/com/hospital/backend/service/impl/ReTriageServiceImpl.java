package com.hospital.backend.service.impl;

import com.hospital.backend.model.ReTriageEvent;
import com.hospital.backend.repository.ReTriageEventRepository;
import com.hospital.backend.service.ReTriageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReTriageServiceImpl implements ReTriageService {

    private final ReTriageEventRepository repository;

    @Override
    public ReTriageEvent recordReTriage(String visitId, String previousCategory, String newCategory,
                                        String reasonForChange, String policyVersion, String clinicianId) {
        if (reasonForChange == null || reasonForChange.isBlank()) {
            throw new IllegalArgumentException("Reason for re-triage is required");
        }
        ReTriageEvent ev = ReTriageEvent.builder()
                .visitId(visitId)
                .previousCategory(previousCategory)
                .newCategory(newCategory)
                .reasonForChange(reasonForChange)
                .policyVersion(policyVersion)
                .clinicianId(clinicianId)
                .occurredAt(Instant.now())
                .build();
        return repository.save(ev);
    }

    @Override
    public List<ReTriageEvent> getHistory(String visitId) {
        return repository.findByVisitIdOrderByOccurredAtAsc(visitId);
    }
}

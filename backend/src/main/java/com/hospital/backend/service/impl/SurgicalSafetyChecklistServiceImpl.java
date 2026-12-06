package com.hospital.backend.service.impl;

import com.hospital.backend.enums.SurgicalSafetyPhase;
import com.hospital.backend.model.SurgicalSafetyChecklist;
import com.hospital.backend.repository.SurgicalSafetyChecklistRepository;
import com.hospital.backend.service.SurgicalSafetyChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SurgicalSafetyChecklistServiceImpl implements SurgicalSafetyChecklistService {

    private final SurgicalSafetyChecklistRepository checklistRepository;

    @Override
    public SurgicalSafetyChecklist signPhase(String caseId, SurgicalSafetyPhase phase, String templateVersion, List<String> items, String actorId) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Checklist items must be explicitly acknowledged");
        }
        var existing = checklistRepository.findByCaseIdAndPhase(caseId, phase);
        if (existing.isPresent() && existing.get().isCompleted()) {
            return existing.get();
        }
        SurgicalSafetyChecklist checklist = existing.orElseGet(() -> SurgicalSafetyChecklist.builder()
                .caseId(caseId)
                .phase(phase)
                .build());
        checklist.setTemplateVersion(templateVersion);
        checklist.setAcknowledgedItems(items);
        checklist.setCompleted(true);
        checklist.setSignedBy(actorId);
        checklist.setSignedAt(Instant.now());
        return checklistRepository.save(checklist);
    }

    @Override
    public boolean isPhaseCompleted(String caseId, SurgicalSafetyPhase phase) {
        return checklistRepository.findByCaseIdAndPhase(caseId, phase)
                .map(SurgicalSafetyChecklist::isCompleted)
                .orElse(false);
    }
}

package com.hospital.backend.service;

import com.hospital.backend.enums.SurgicalSafetyPhase;
import com.hospital.backend.model.SurgicalSafetyChecklist;

import java.util.List;

public interface SurgicalSafetyChecklistService {
    SurgicalSafetyChecklist signPhase(String caseId, SurgicalSafetyPhase phase, String templateVersion, List<String> items, String actorId);
    boolean isPhaseCompleted(String caseId, SurgicalSafetyPhase phase);
}

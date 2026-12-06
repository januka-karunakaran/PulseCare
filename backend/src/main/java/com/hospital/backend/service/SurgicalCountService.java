package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalCountRecord;

public interface SurgicalCountService {
    SurgicalCountRecord recordCount(String caseId, String phase, String category, int expected, int actual, String witnessId, String actorId);
    SurgicalCountRecord resolveDiscrepancy(String recordId, String resolutionNote, String actorId);
    boolean hasUnresolvedDiscrepancy(String caseId);
}

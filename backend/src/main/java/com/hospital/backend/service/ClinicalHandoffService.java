package com.hospital.backend.service;

import com.hospital.backend.model.ClinicalHandoff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ClinicalHandoffService {
    ClinicalHandoff createHandoff(String fromUserId, ClinicalHandoff handoff);
    ClinicalHandoff acknowledgeHandoff(String handoffId, String toUserId, String notes);
    Page<ClinicalHandoff> getPendingHandoffsForUser(String toUserId, Pageable pageable);
    List<ClinicalHandoff> getPatientHandoffs(String patientId);
}

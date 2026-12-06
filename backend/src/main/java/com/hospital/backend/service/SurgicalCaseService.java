package com.hospital.backend.service;

import com.hospital.backend.dto.or.CreateSurgicalCaseRequest;
import com.hospital.backend.enums.SurgicalCaseStatus;
import com.hospital.backend.model.SurgicalCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SurgicalCaseService {
    SurgicalCase createCase(CreateSurgicalCaseRequest request, String requestorId);
    SurgicalCase transitionStatus(String caseId, SurgicalCaseStatus targetStatus, String reason, String actorId);
    SurgicalCase getCaseForActor(String caseId, String actorId, boolean isStaffOrAdmin);
    Page<SurgicalCase> listByPatient(String patientId, Pageable pageable);
}

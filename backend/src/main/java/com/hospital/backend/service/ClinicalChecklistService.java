package com.hospital.backend.service;

import com.hospital.backend.enums.ChecklistType;
import com.hospital.backend.model.ClinicalChecklist;

import java.util.List;

public interface ClinicalChecklistService {
    ClinicalChecklist createChecklist(String patientId, String admissionId, ChecklistType type, List<ClinicalChecklist.ChecklistItem> items);
    ClinicalChecklist toggleItem(String checklistId, String itemCode, boolean checked, String userId);
    List<ClinicalChecklist> getPatientChecklists(String patientId);
}

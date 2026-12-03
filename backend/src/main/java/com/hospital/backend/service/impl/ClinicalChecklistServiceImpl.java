package com.hospital.backend.service.impl;

import com.hospital.backend.enums.ChecklistType;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.ClinicalChecklist;
import com.hospital.backend.repository.ClinicalChecklistRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ClinicalChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicalChecklistServiceImpl implements ClinicalChecklistService {

    private final ClinicalChecklistRepository checklistRepository;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public ClinicalChecklist createChecklist(String patientId, String admissionId, ChecklistType type, List<ClinicalChecklist.ChecklistItem> items) {
        ClinicalChecklist checklist = ClinicalChecklist.builder()
                .patientId(patientId)
                .admissionId(admissionId)
                .checklistType(type)
                .items(items)
                .completed(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return checklistRepository.save(checklist);
    }

    @Override
    @Transactional
    public ClinicalChecklist toggleItem(String checklistId, String itemCode, boolean checked, String userId) {
        ClinicalChecklist checklist = checklistRepository.findById(checklistId)
                .orElseThrow(() -> new ResourceNotFoundException("Checklist not found: " + checklistId));

        for (ClinicalChecklist.ChecklistItem item : checklist.getItems()) {
            if (item.getCode().equals(itemCode)) {
                item.setChecked(checked);
                item.setCheckedByUserId(userId);
                item.setCheckedAt(Instant.now());
                break;
            }
        }

        boolean allChecked = checklist.getItems().stream().allMatch(ClinicalChecklist.ChecklistItem::isChecked);
        checklist.setCompleted(allChecked);
        if (allChecked) {
            checklist.setCompletedByUserId(userId);
            checklist.setCompletedAt(Instant.now());
            auditService.audit(checklist.getPatientId(), "CLINICAL_CHECKLIST", checklist.getId(),
                    ClinicalAuditAction.CLINICAL_CHECKLIST_COMPLETED, "SUCCESS", null,
                    "Checklist completed: " + checklist.getChecklistType());
        }
        checklist.setUpdatedAt(Instant.now());
        return checklistRepository.save(checklist);
    }

    @Override
    public List<ClinicalChecklist> getPatientChecklists(String patientId) {
        return checklistRepository.findByPatientId(patientId);
    }
}

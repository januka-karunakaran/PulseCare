package com.hospital.backend.service.lis;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.enums.lis.LisProcessingStage;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabProcessingRecord;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabProcessingRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LisProcessingService {

    private static final Map<LisProcessingStage, Set<LisProcessingStage>> ALLOWED_TRANSITIONS =
            new EnumMap<>(LisProcessingStage.class);

    static {
        ALLOWED_TRANSITIONS.put(LisProcessingStage.ACCESSIONED, EnumSet.of(
                LisProcessingStage.SORTED, LisProcessingStage.ANALYZING, LisProcessingStage.ON_HOLD, LisProcessingStage.CANCELLED));
        ALLOWED_TRANSITIONS.put(LisProcessingStage.SORTED, EnumSet.of(
                LisProcessingStage.ALIQUOTED, LisProcessingStage.ANALYZING, LisProcessingStage.ON_HOLD, LisProcessingStage.CANCELLED));
        ALLOWED_TRANSITIONS.put(LisProcessingStage.ALIQUOTED, EnumSet.of(
                LisProcessingStage.ANALYZING, LisProcessingStage.ON_HOLD, LisProcessingStage.CANCELLED));
        ALLOWED_TRANSITIONS.put(LisProcessingStage.ANALYZING, EnumSet.of(
                LisProcessingStage.TECHNICAL_REVIEW, LisProcessingStage.COMPLETED, LisProcessingStage.ON_HOLD, LisProcessingStage.CANCELLED));
        ALLOWED_TRANSITIONS.put(LisProcessingStage.TECHNICAL_REVIEW, EnumSet.of(
                LisProcessingStage.COMPLETED, LisProcessingStage.ON_HOLD, LisProcessingStage.CANCELLED));
        ALLOWED_TRANSITIONS.put(LisProcessingStage.ON_HOLD, EnumSet.of(
                LisProcessingStage.SORTED, LisProcessingStage.ANALYZING, LisProcessingStage.TECHNICAL_REVIEW, LisProcessingStage.CANCELLED));
        ALLOWED_TRANSITIONS.put(LisProcessingStage.COMPLETED, EnumSet.noneOf(LisProcessingStage.class));
        ALLOWED_TRANSITIONS.put(LisProcessingStage.CANCELLED, EnumSet.noneOf(LisProcessingStage.class));
    }

    private final LabProcessingRecordRepository processingRepository;
    private final LabSpecimenRepository specimenRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabProcessingRecord startProcessing(String specimenId, String testCode, String instrumentId, String method) {
        LabSpecimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + specimenId));
        if (specimen.getCollectionStatus() != SpecimenStatus.ACCESSIONED
                && specimen.getCollectionStatus() != SpecimenStatus.IN_PROCESS) {
            throw new BadRequestException("Specimen must be ACCESSIONED before processing; current status: " + specimen.getCollectionStatus());
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        LabProcessingRecord record = LabProcessingRecord.builder()
                .labOrderId(specimen.getLabOrderId())
                .specimenId(specimen.getId())
                .patientId(specimen.getPatientId())
                .testCode(testCode != null ? testCode.trim().toUpperCase() : null)
                .department(specimen.getDepartment())
                .currentStage(LisProcessingStage.ANALYZING)
                .instrumentId(instrumentId)
                .method(method)
                .performedByUserId(actor.getId())
                .startedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();
        record.getStageHistory().add(LabProcessingRecord.StageTransitionEntry.builder()
                .fromStage(LisProcessingStage.ACCESSIONED)
                .toStage(LisProcessingStage.ANALYZING)
                .actorUserId(actor.getId())
                .notes("Processing started")
                .occurredAt(now)
                .build());
        LabProcessingRecord saved = processingRepository.save(record);
        auditService.audit(specimen.getPatientId(), "LabProcessingRecord", saved.getId(),
                ClinicalAuditAction.LIS_PROCESSING_STAGE_CHANGED, "SUCCESS", null,
                "Started processing specimen " + specimen.getSpecimenNumber());
        return saved;
    }

    public LabProcessingRecord transitionStage(String recordId, LisProcessingStage targetStage, String notes) {
        LabProcessingRecord record = processingRepository.findById(recordId)
                .orElseThrow(() -> new ResourceNotFoundException("Processing record not found: " + recordId));
        LisProcessingStage current = record.getCurrentStage();
        Set<LisProcessingStage> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(LisProcessingStage.class));
        if (!allowed.contains(targetStage)) {
            throw new BadRequestException("Invalid processing stage transition from " + current + " to " + targetStage);
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        record.setCurrentStage(targetStage);
        if (targetStage == LisProcessingStage.COMPLETED) {
            record.setCompletedAt(now);
        }
        record.setUpdatedAt(now);
        record.getStageHistory().add(LabProcessingRecord.StageTransitionEntry.builder()
                .fromStage(current)
                .toStage(targetStage)
                .actorUserId(actor.getId())
                .notes(notes)
                .occurredAt(now)
                .build());
        LabProcessingRecord saved = processingRepository.save(record);
        auditService.audit(record.getPatientId(), "LabProcessingRecord", saved.getId(),
                ClinicalAuditAction.LIS_PROCESSING_STAGE_CHANGED, "SUCCESS", null,
                current + " -> " + targetStage);
        return saved;
    }

    public List<LabProcessingRecord> getBySpecimen(String specimenId) {
        return processingRepository.findBySpecimenId(specimenId);
    }
}

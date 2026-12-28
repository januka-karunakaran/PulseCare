package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.RecordQcRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.lis.LisQcStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabQualityControlRecord;
import com.hospital.backend.repository.lis.LabQualityControlRecordRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LisQualityControlService {

    private final LabQualityControlRecordRepository qcRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabQualityControlRecord recordQcRun(RecordQcRequest request) {
        if (request.getAcceptableMin() > request.getAcceptableMax()) {
            throw new BadRequestException("acceptableMin cannot exceed acceptableMax");
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        boolean withinBounds = request.getMeasuredValue() >= request.getAcceptableMin()
                && request.getMeasuredValue() <= request.getAcceptableMax();
        LisQcStatus status = withinBounds ? LisQcStatus.PENDING : LisQcStatus.FAILED;
        LabQualityControlRecord saved = qcRepository.save(LabQualityControlRecord.builder()
                .testCode(request.getTestCode().trim().toUpperCase())
                .instrumentId(request.getInstrumentId().trim())
                .controlMaterialLot(request.getControlMaterialLot().trim())
                .controlLevel(request.getControlLevel() != null ? request.getControlLevel().trim().toUpperCase() : "NORMAL")
                .measuredValue(request.getMeasuredValue())
                .unit(request.getUnit().trim())
                .acceptableMin(request.getAcceptableMin())
                .acceptableMax(request.getAcceptableMax())
                .qcStatus(status)
                .performedByUserId(actor.getId())
                .performedAt(now)
                .expiresAt(request.getExpiresAt() != null ? request.getExpiresAt() : now.plus(24, ChronoUnit.HOURS))
                .notes(request.getNotes())
                .build());
        auditService.audit(null, "LabQualityControlRecord", saved.getId(),
                ClinicalAuditAction.LIS_QC_RECORDED, "SUCCESS", null,
                "Recorded QC for " + saved.getTestCode() + " -> " + status);
        return saved;
    }

    public List<LabQualityControlRecord> getRecentQc() {
        return qcRepository.findTop50ByOrderByPerformedAtDesc();
    }
}

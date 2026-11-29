package com.hospital.backend.service.impl;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.BatchStatus;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.RecallLevel;
import com.hospital.backend.enums.RecallStatus;
import com.hospital.backend.enums.StockMovementType;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.*;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.BatchRecallService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BatchRecallServiceImpl implements BatchRecallService {

    private final BatchRecallRepository recallRepository;
    private final DisposalRecordRepository disposalRepository;
    private final PharmacyMedicineRepository medicineRepository;
    private final PharmacyStockBatchRepository stockBatchRepository;
    private final PharmacyStockMovementRepository stockMovementRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public BatchRecallResponseDTO initiateRecall(InitiateRecallRequest request) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can initiate batch recalls");
        }

        PharmacyMedicine med = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + request.getMedicineId()));

        User user = authz.getCurrentUser();
        String batchNum = request.getBatchNumber().trim().toUpperCase();
        Instant now = Instant.now();

        // 1. Find all batches matching medicine and batch number
        List<PharmacyStockBatch> affectedBatches = stockBatchRepository.findByMedicineIdAndStatus(med.getId(), BatchStatus.AVAILABLE)
                .stream()
                .filter(b -> b.getBatchNumber().equalsIgnoreCase(batchNum))
                .toList();

        double totalQuarantined = 0.0;
        for (PharmacyStockBatch b : affectedBatches) {
            double avail = b.getQuantityAvailable() != null ? b.getQuantityAvailable() : 0.0;
            totalQuarantined += avail;

            // Zero out available quantity and transition to RECALLED
            b.setQuantityAvailable(0.0);
            b.setStatus(BatchStatus.RECALLED);
            b.setUpdatedAt(now);
            stockBatchRepository.save(b);

            // Record stock movement
            PharmacyStockMovement movement = PharmacyStockMovement.builder()
                    .medicineId(med.getId())
                    .batchId(b.getId())
                    .movementType(StockMovementType.STOCK_QUARANTINED)
                    .quantity(avail)
                    .unit(b.getStockUnit())
                    .unitCost(b.getUnitCost())
                    .referenceType("BATCH_RECALL")
                    .referenceId(batchNum)
                    .actorUserId(user != null ? user.getId() : "SYSTEM")
                    .actorRole("ADMIN")
                    .occurredAt(now)
                    .reasonCode("BATCH_RECALLED: " + request.getReason())
                    .build();
            stockMovementRepository.save(movement);
        }

        String recallNum = generateRecallNumber();
        BatchRecall recall = BatchRecall.builder()
                .recallNumber(recallNum)
                .medicineId(med.getId())
                .medicineCode(med.getMedicineCode())
                .medicineName(med.getGenericName())
                .batchNumber(batchNum)
                .reason(request.getReason().trim())
                .recallLevel(request.getRecallLevel() != null ? request.getRecallLevel() : RecallLevel.HOSPITAL_LEVEL)
                .status(RecallStatus.ACTIVE)
                .quarantinedQuantity(totalQuarantined)
                .authorityReference(request.getAuthorityReference() != null ? request.getAuthorityReference().trim() : null)
                .initiatedByUserId(user != null ? user.getId() : "SYSTEM")
                .initiatedAt(now)
                .createdAt(now)
                .updatedAt(now)
                .build();

        BatchRecall saved = recallRepository.save(recall);
        auditService.audit(null, "BatchRecall", saved.getId(),
                ClinicalAuditAction.BATCH_RECALLED, "SUCCESS", null,
                String.format("Batch Recall %s initiated for %s lot %s. Quarantined Qty: %.2f",
                        saved.getRecallNumber(), med.getMedicineCode(), batchNum, totalQuarantined));

        log.warn("Initiated batch recall {} for medicine {} batch {}, quarantined {} units",
                saved.getRecallNumber(), med.getMedicineCode(), batchNum, totalQuarantined);
        return mapToDTO(saved);
    }

    @Override
    public BatchRecallResponseDTO resolveRecall(String id, String resolutionNotes) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Only Administrators can resolve batch recalls");
        }

        BatchRecall recall = recallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Batch recall not found with id: " + id));

        if (recall.getStatus() != RecallStatus.ACTIVE) {
            throw new BadRequestException("Recall is not in ACTIVE status");
        }

        recall.setStatus(RecallStatus.RESOLVED);
        recall.setResolutionNotes(resolutionNotes != null ? resolutionNotes.trim() : "Resolved");
        recall.setResolvedAt(Instant.now());
        recall.setUpdatedAt(Instant.now());

        BatchRecall saved = recallRepository.save(recall);
        return mapToDTO(saved);
    }

    @Override
    public BatchRecallResponseDTO getRecallById(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view batch recalls");
        }
        BatchRecall recall = recallRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Batch recall not found with id: " + id));
        return mapToDTO(recall);
    }

    @Override
    public Page<BatchRecallResponseDTO> listRecalls(RecallStatus status, Pageable pageable) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view batch recalls");
        }
        if (status != null) {
            return recallRepository.findByStatus(status, pageable).map(this::mapToDTO);
        } else {
            return recallRepository.findAll(pageable).map(this::mapToDTO);
        }
    }

    @Override
    @Transactional
    public DisposalRecordResponseDTO disposeStock(DisposeStockRequest request) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can authorize stock disposal");
        }

        PharmacyStockBatch batch = stockBatchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found with id: " + request.getBatchId()));

        PharmacyMedicine med = medicineRepository.findById(batch.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + batch.getMedicineId()));

        User user = authz.getCurrentUser();
        Instant now = Instant.now();

        double disposeQty = request.getQuantity();
        BigDecimal unitCost = batch.getUnitCost() != null ? batch.getUnitCost() : BigDecimal.ZERO;
        BigDecimal totalCost = unitCost.multiply(BigDecimal.valueOf(disposeQty)).setScale(2, RoundingMode.HALF_UP);

        // Update batch: if active stock was disposed, reduce available; otherwise mark DEPLETED
        if (batch.getQuantityAvailable() != null && batch.getQuantityAvailable() >= disposeQty) {
            batch.setQuantityAvailable(batch.getQuantityAvailable() - disposeQty);
        }
        if (batch.getQuantityAvailable() != null && batch.getQuantityAvailable() <= 0.0) {
            batch.setStatus(BatchStatus.DEPLETED);
        }
        batch.setUpdatedAt(now);
        stockBatchRepository.save(batch);

        // Record stock movement write-off
        PharmacyStockMovement movement = PharmacyStockMovement.builder()
                .medicineId(med.getId())
                .batchId(batch.getId())
                .movementType(StockMovementType.STOCK_WRITTEN_OFF)
                .quantity(disposeQty)
                .unit(batch.getStockUnit())
                .unitCost(unitCost)
                .totalCost(totalCost)
                .referenceType("DISPOSAL")
                .referenceId(request.getCertificateReference() != null ? request.getCertificateReference().trim() : "DISPOSAL")
                .actorUserId(user != null ? user.getId() : "SYSTEM")
                .actorRole("ADMIN")
                .occurredAt(now)
                .reasonCode("STOCK_DISPOSAL: " + request.getReason())
                .build();
        stockMovementRepository.save(movement);

        DisposalRecord record = DisposalRecord.builder()
                .disposalNumber(generateDisposalNumber())
                .medicineId(med.getId())
                .medicineCode(med.getMedicineCode())
                .medicineName(med.getGenericName())
                .batchId(batch.getId())
                .batchNumber(batch.getBatchNumber())
                .disposedQuantity(disposeQty)
                .unitCost(unitCost)
                .totalDisposedCost(totalCost)
                .reason(request.getReason().trim())
                .disposalMethod(request.getDisposalMethod().trim())
                .authorizedByUserId(user != null ? user.getId() : "SYSTEM")
                .witnessName(request.getWitnessName() != null ? request.getWitnessName().trim() : null)
                .certificateReference(request.getCertificateReference() != null ? request.getCertificateReference().trim() : null)
                .disposedAt(now)
                .createdAt(now)
                .build();

        DisposalRecord saved = disposalRepository.save(record);

        auditService.audit(null, "DisposalRecord", saved.getId(),
                ClinicalAuditAction.BATCH_DISPOSED, "SUCCESS", null,
                String.format("Disposed %.2f units of %s (batch %s). Cost: %s. Method: %s",
                        disposeQty, med.getMedicineCode(), batch.getBatchNumber(), totalCost, request.getDisposalMethod()));

        log.warn("Disposed stock: {} units of {} ({})", disposeQty, med.getMedicineCode(), batch.getBatchNumber());
        return mapToDTO(saved);
    }

    private synchronized String generateRecallNumber() {
        int year = Year.now().getValue();
        long count = recallRepository.count() + 1;
        return String.format("REC-%d-%05d", year, count);
    }

    private synchronized String generateDisposalNumber() {
        int year = Year.now().getValue();
        long count = disposalRepository.count() + 1;
        return String.format("DISP-%d-%05d", year, count);
    }

    private BatchRecallResponseDTO mapToDTO(BatchRecall r) {
        return BatchRecallResponseDTO.builder()
                .id(r.getId())
                .recallNumber(r.getRecallNumber())
                .medicineId(r.getMedicineId())
                .medicineCode(r.getMedicineCode())
                .medicineName(r.getMedicineName())
                .batchNumber(r.getBatchNumber())
                .reason(r.getReason())
                .recallLevel(r.getRecallLevel())
                .status(r.getStatus())
                .quarantinedQuantity(r.getQuarantinedQuantity())
                .authorityReference(r.getAuthorityReference())
                .initiatedByUserId(r.getInitiatedByUserId())
                .initiatedAt(r.getInitiatedAt())
                .resolvedAt(r.getResolvedAt())
                .resolutionNotes(r.getResolutionNotes())
                .createdAt(r.getCreatedAt())
                .build();
    }

    private DisposalRecordResponseDTO mapToDTO(DisposalRecord d) {
        return DisposalRecordResponseDTO.builder()
                .id(d.getId())
                .disposalNumber(d.getDisposalNumber())
                .medicineId(d.getMedicineId())
                .medicineCode(d.getMedicineCode())
                .medicineName(d.getMedicineName())
                .batchId(d.getBatchId())
                .batchNumber(d.getBatchNumber())
                .disposedQuantity(d.getDisposedQuantity())
                .unitCost(d.getUnitCost())
                .totalDisposedCost(d.getTotalDisposedCost())
                .reason(d.getReason())
                .disposalMethod(d.getDisposalMethod())
                .authorizedByUserId(d.getAuthorizedByUserId())
                .witnessName(d.getWitnessName())
                .certificateReference(d.getCertificateReference())
                .disposedAt(d.getDisposedAt())
                .createdAt(d.getCreatedAt())
                .build();
    }
}

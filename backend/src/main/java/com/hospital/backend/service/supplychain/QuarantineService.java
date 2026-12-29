package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainBatchStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.QuarantineRecord;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.repository.supplychain.QuarantineRecordRepository;
import com.hospital.backend.repository.supplychain.SupplyChainBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuarantineService {

    private final QuarantineRecordRepository quarantineRepository;
    private final SupplyChainBatchRepository batchRepository;
    private final StockLedgerService ledgerService;

    public QuarantineRecord quarantineBatch(
            String facilityId,
            String batchId,
            String reasonType,
            String reasonNotes,
            String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        SupplyChainBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found: " + batchId));
        if (!tenant.equals(batch.getFacilityId())) {
            throw new IllegalStateException("Cross-facility quarantine access denied");
        }
        if (batch.getRemainingQuantity() == null || batch.getRemainingQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Cannot quarantine a depleted batch");
        }

        boolean recall = "PRODUCT_RECALL".equalsIgnoreCase(reasonType);
        batch.setStatus(recall ? SupplyChainBatchStatus.RECALLED : SupplyChainBatchStatus.QUARANTINED);
        batchRepository.save(batch);

        ledgerService.recordMovement(
                tenant, batch.getItemId(), batch.getSku(), batch.getLocationId(), batch.getId(),
                SupplyChainMovementType.QUARANTINE, batch.getRemainingQuantity(), BigDecimal.ZERO,
                "QUARANTINE", batch.getId(), "QUAR-" + batch.getId() + "-" + Instant.now().toEpochMilli(),
                actorUserId, "ADMIN", reasonType);

        return quarantineRepository.save(QuarantineRecord.builder()
                .facilityId(tenant)
                .batchId(batch.getId())
                .batchNumber(batch.getBatchNumber())
                .itemId(batch.getItemId())
                .sku(batch.getSku())
                .locationId(batch.getLocationId())
                .quantity(batch.getRemainingQuantity())
                .reasonType(reasonType != null ? reasonType : "SUPPLIER_QUALITY")
                .reasonNotes(reasonNotes)
                .status("QUARANTINED")
                .quarantinedByUserId(actorUserId)
                .quarantinedAt(Instant.now())
                .build());
    }

    public QuarantineRecord releaseQuarantine(String facilityId, String quarantineId, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        QuarantineRecord rec = quarantineRepository.findById(quarantineId)
                .orElseThrow(() -> new IllegalArgumentException("Quarantine record not found: " + quarantineId));
        if (!tenant.equals(rec.getFacilityId())) {
            throw new IllegalStateException("Cross-facility quarantine access denied");
        }
        if (!"QUARANTINED".equals(rec.getStatus())) {
            throw new IllegalStateException("Quarantine record already resolved");
        }
        SupplyChainBatch batch = batchRepository.findById(rec.getBatchId())
                .orElseThrow(() -> new IllegalArgumentException("Batch not found"));
        if (batch.getExpiryDate() != null && !batch.getExpiryDate().isAfter(LocalDate.now())) {
            throw new IllegalStateException("Cannot release expired batch from quarantine");
        }
        if (batch.getStatus() == SupplyChainBatchStatus.RECALLED) {
            throw new IllegalStateException("Cannot release recalled batch to usable stock");
        }

        batch.setStatus(SupplyChainBatchStatus.ACTIVE);
        batchRepository.save(batch);

        ledgerService.recordMovement(
                tenant, rec.getItemId(), rec.getSku(), rec.getLocationId(), rec.getBatchId(),
                SupplyChainMovementType.QUARANTINE_RELEASE, rec.getQuantity(), BigDecimal.ZERO,
                "QUARANTINE", rec.getId(), "QREL-" + rec.getId(),
                actorUserId, "ADMIN", "QUARANTINE_RELEASED");

        rec.setStatus("RELEASED");
        rec.setResolvedByUserId(actorUserId);
        rec.setResolvedAt(Instant.now());
        return quarantineRepository.save(rec);
    }

    public QuarantineRecord disposeQuarantined(String facilityId, String quarantineId, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        QuarantineRecord rec = quarantineRepository.findById(quarantineId)
                .orElseThrow(() -> new IllegalArgumentException("Quarantine record not found: " + quarantineId));
        if (!tenant.equals(rec.getFacilityId())) {
            throw new IllegalStateException("Cross-facility quarantine access denied");
        }
        if (!"QUARANTINED".equals(rec.getStatus())) {
            throw new IllegalStateException("Quarantine record already resolved");
        }

        SupplyChainBatch batch = batchRepository.findById(rec.getBatchId())
                .orElseThrow(() -> new IllegalArgumentException("Batch not found"));
        batch.setRemainingQuantity(BigDecimal.ZERO);
        batch.setStatus(SupplyChainBatchStatus.DEPLETED);
        batchRepository.save(batch);

        ledgerService.recordMovement(
                tenant, rec.getItemId(), rec.getSku(), rec.getLocationId(), rec.getBatchId(),
                SupplyChainMovementType.QUARANTINE_RELEASE, rec.getQuantity(), BigDecimal.ZERO,
                "QUARANTINE_DISPOSAL", rec.getId(), "QDISP-REL-" + rec.getId(),
                actorUserId, "ADMIN", "DISPOSAL_RELEASE");
        ledgerService.recordMovement(
                tenant, rec.getItemId(), rec.getSku(), rec.getLocationId(), rec.getBatchId(),
                SupplyChainMovementType.WRITE_OFF, rec.getQuantity(), BigDecimal.ZERO,
                "QUARANTINE_DISPOSAL", rec.getId(), "QDISP-WO-" + rec.getId(),
                actorUserId, "ADMIN", "QUARANTINED_DISPOSAL");

        rec.setStatus("DISPOSED");
        rec.setResolvedByUserId(actorUserId);
        rec.setResolvedAt(Instant.now());
        return quarantineRepository.save(rec);
    }

    public List<QuarantineRecord> list(String facilityId, String status) {
        String tenant = normalizeFacility(facilityId);
        return (status != null && !status.isBlank())
                ? quarantineRepository.findByFacilityIdAndStatusOrderByQuarantinedAtDesc(tenant, status.trim().toUpperCase())
                : quarantineRepository.findByFacilityIdOrderByQuarantinedAtDesc(tenant);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

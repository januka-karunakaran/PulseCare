package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.AdjustmentType;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockAdjustment;
import com.hospital.backend.repository.supplychain.StockAdjustmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockAdjustmentService {

    private static final BigDecimal MATERIAL_THRESHOLD = new BigDecimal("50");

    private final StockAdjustmentRepository adjustmentRepository;
    private final StockLedgerService ledgerService;

    public StockAdjustment requestAdjustment(String facilityId, StockAdjustment req, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        if (req.getQuantity() == null || req.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Adjustment quantity must be strictly positive");
        }
        if (req.getReasonCode() == null || req.getReasonCode().isBlank()) {
            throw new IllegalArgumentException("Adjustment reason code is required");
        }
        if (req.getAdjustmentType() == AdjustmentType.WRITE_OFF
                && (req.getSupportingEvidenceRef() == null || req.getSupportingEvidenceRef().isBlank())) {
            throw new IllegalArgumentException("Supporting evidence reference is required for write-offs");
        }
        boolean material = req.getAdjustmentType() == AdjustmentType.WRITE_OFF
                || req.getQuantity().compareTo(MATERIAL_THRESHOLD) >= 0;

        return adjustmentRepository.save(StockAdjustment.builder()
                .facilityId(tenant)
                .adjustmentNumber("ADJ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .locationId(req.getLocationId())
                .itemId(req.getItemId())
                .sku(req.getSku())
                .batchId(req.getBatchId())
                .adjustmentType(req.getAdjustmentType())
                .quantity(req.getQuantity())
                .reasonCode(req.getReasonCode().trim())
                .supportingEvidenceRef(req.getSupportingEvidenceRef())
                .materialAdjustment(material)
                .status("PENDING_APPROVAL")
                .requestedByUserId(actorUserId)
                .requestedAt(Instant.now())
                .build());
    }

    public StockAdjustment approveAdjustment(String facilityId, String id, String actorUserId, String actorRole) {
        String tenant = normalizeFacility(facilityId);
        StockAdjustment adj = adjustmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock adjustment not found: " + id));
        if (!tenant.equals(adj.getFacilityId())) {
            throw new IllegalStateException("Cross-facility adjustment access denied");
        }
        if (!"PENDING_APPROVAL".equals(adj.getStatus())) {
            throw new IllegalStateException("Adjustment is not pending approval");
        }
        if (actorUserId != null && actorUserId.equalsIgnoreCase(adj.getRequestedByUserId())) {
            throw new SecurityException("Segregation of duties: requester cannot approve own adjustment");
        }
        if (adj.isMaterialAdjustment() && !"ADMIN".equalsIgnoreCase(actorRole) && !"ROLE_ADMIN".equalsIgnoreCase(actorRole)) {
            throw new SecurityException("Elevated ADMIN authorization required for material adjustments or write-offs");
        }

        SupplyChainMovementType movType = switch (adj.getAdjustmentType()) {
            case INCREASE -> SupplyChainMovementType.ADJUSTMENT_IN;
            case DECREASE -> SupplyChainMovementType.ADJUSTMENT_OUT;
            case WRITE_OFF -> SupplyChainMovementType.WRITE_OFF;
        };

        ledgerService.recordMovement(
                tenant, adj.getItemId(), adj.getSku(), adj.getLocationId(), adj.getBatchId(),
                movType, adj.getQuantity(), BigDecimal.ZERO,
                "STOCK_ADJUSTMENT", adj.getId(), "ADJ-POST-" + adj.getId(),
                actorUserId, actorRole, adj.getReasonCode());

        adj.setStatus("APPROVED");
        adj.setApprovedByUserId(actorUserId);
        adj.setApprovedAt(Instant.now());
        return adjustmentRepository.save(adj);
    }

    public List<StockAdjustment> list(String facilityId) {
        return adjustmentRepository.findByFacilityIdOrderByRequestedAtDesc(normalizeFacility(facilityId));
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

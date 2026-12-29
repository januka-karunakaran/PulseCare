package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.ReturnCondition;
import com.hospital.backend.enums.supplychain.ReturnDisposition;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.DepartmentStockReturn;
import com.hospital.backend.repository.supplychain.DepartmentStockReturnRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentStockReturnService {

    private final DepartmentStockReturnRepository returnRepository;
    private final StockLedgerService ledgerService;

    public DepartmentStockReturn submitReturn(String facilityId, DepartmentStockReturn req, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        if (req.getOriginalIssueId() == null || req.getOriginalIssueId().isBlank()) {
            throw new IllegalArgumentException("Original issue reference is required");
        }
        if (req.getReturnedQuantity() == null || req.getReturnedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Returned quantity must be strictly positive");
        }
        if (req.getCondition() == null) {
            throw new IllegalArgumentException("Return condition is required");
        }
        return returnRepository.save(DepartmentStockReturn.builder()
                .facilityId(tenant)
                .originalIssueId(req.getOriginalIssueId())
                .department(req.getDepartment())
                .returnLocationId(req.getReturnLocationId())
                .itemId(req.getItemId())
                .sku(req.getSku())
                .batchId(req.getBatchId())
                .returnedQuantity(req.getReturnedQuantity())
                .condition(req.getCondition())
                .disposition(ReturnDisposition.PENDING_INSPECTION)
                .returnedByUserId(actorUserId)
                .returnedAt(Instant.now())
                .build());
    }

    public DepartmentStockReturn inspectReturn(
            String facilityId,
            String id,
            ReturnDisposition decision,
            String notes,
            String actorUserId,
            String actorRole) {
        String tenant = normalizeFacility(facilityId);
        DepartmentStockReturn ret = returnRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Return record not found: " + id));
        if (!tenant.equals(ret.getFacilityId())) {
            throw new IllegalStateException("Cross-facility return access denied");
        }
        if (ret.getDisposition() != ReturnDisposition.PENDING_INSPECTION) {
            throw new IllegalStateException("Return already inspected: " + ret.getDisposition());
        }
        if (decision == ReturnDisposition.RESTOCKED && ret.getCondition() != ReturnCondition.GOOD_UNOPENED) {
            throw new IllegalStateException("Cannot restock non-pristine/contaminated/expired stock: " + ret.getCondition());
        }

        if (decision == ReturnDisposition.RESTOCKED) {
            ledgerService.recordMovement(
                    tenant, ret.getItemId(), ret.getSku(), ret.getReturnLocationId(), ret.getBatchId(),
                    SupplyChainMovementType.RETURN_IN, ret.getReturnedQuantity(), BigDecimal.ZERO,
                    "DEPARTMENT_RETURN", ret.getId(), "RET-IN-" + ret.getId(),
                    actorUserId, actorRole, "RETURN_RESTOCKED");
        } else if (decision == ReturnDisposition.QUARANTINED) {
            ledgerService.recordMovement(
                    tenant, ret.getItemId(), ret.getSku(), ret.getReturnLocationId(), ret.getBatchId(),
                    SupplyChainMovementType.RETURN_IN, ret.getReturnedQuantity(), BigDecimal.ZERO,
                    "DEPARTMENT_RETURN", ret.getId(), "RET-Q-IN-" + ret.getId(),
                    actorUserId, actorRole, "RETURN_TO_QUARANTINE");
            ledgerService.recordMovement(
                    tenant, ret.getItemId(), ret.getSku(), ret.getReturnLocationId(), ret.getBatchId(),
                    SupplyChainMovementType.QUARANTINE, ret.getReturnedQuantity(), BigDecimal.ZERO,
                    "DEPARTMENT_RETURN", ret.getId(), "RET-Q-" + ret.getId(),
                    actorUserId, actorRole, "QUARANTINE_" + ret.getCondition());
        }

        ret.setDisposition(decision);
        ret.setInspectionNotes(notes);
        ret.setInspectedByUserId(actorUserId);
        ret.setInspectedAt(Instant.now());
        return returnRepository.save(ret);
    }

    public List<DepartmentStockReturn> list(String facilityId) {
        return returnRepository.findByFacilityIdOrderByReturnedAtDesc(normalizeFacility(facilityId));
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

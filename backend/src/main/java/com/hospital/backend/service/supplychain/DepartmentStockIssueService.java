package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.DepartmentStockIssue;
import com.hospital.backend.repository.supplychain.DepartmentStockIssueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentStockIssueService {

    private final DepartmentStockIssueRepository issueRepository;
    private final StockLocationService locationService;
    private final SupplyChainBatchService batchService;
    private final StockLedgerService ledgerService;

    public DepartmentStockIssue issueToDepartment(String facilityId, DepartmentStockIssue req, String actorUserId, String actorRole) {
        String tenant = normalizeFacility(facilityId);
        if (req.getRequestingDepartment() == null || req.getRequestingDepartment().isBlank()) {
            throw new IllegalArgumentException("Requesting department is required");
        }
        if (req.getIssuingLocationId() == null || req.getIssuingLocationId().isBlank()) {
            throw new IllegalArgumentException("Issuing location is required");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("At least one issue item is required");
        }
        locationService.assertLocationAccess(tenant, req.getIssuingLocationId(), actorRole);

        String issueNumber = "ISS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Instant now = Instant.now();

        for (DepartmentStockIssue.IssueLine line : req.getItems()) {
            if (line.getQuantity() == null || line.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Issue quantity must be strictly positive");
            }
            if (line.getBatchId() != null && !line.getBatchId().isBlank()) {
                batchService.consumeFromBatch(tenant, line.getBatchId(), line.getQuantity());
            }
            ledgerService.recordMovement(
                    tenant,
                    line.getItemId(),
                    line.getSku(),
                    req.getIssuingLocationId(),
                    line.getBatchId(),
                    SupplyChainMovementType.ISSUE,
                    line.getQuantity(),
                    BigDecimal.ZERO,
                    "DEPARTMENT_ISSUE",
                    issueNumber,
                    "ISS-" + issueNumber + "-" + line.getItemId(),
                    actorUserId,
                    actorRole,
                    "DEPT_ISSUE_" + req.getRequestingDepartment().trim().toUpperCase());
        }

        return issueRepository.save(DepartmentStockIssue.builder()
                .facilityId(tenant)
                .issueNumber(issueNumber)
                .requestingDepartment(req.getRequestingDepartment().trim().toUpperCase())
                .issuingLocationId(req.getIssuingLocationId())
                .requestedByUserId(req.getRequestedByUserId() != null ? req.getRequestedByUserId() : actorUserId)
                .issuedByUserId(actorUserId)
                .items(req.getItems())
                .status("ISSUED")
                .issuedAt(now)
                .build());
    }

    public List<DepartmentStockIssue> list(String facilityId, String department) {
        String tenant = normalizeFacility(facilityId);
        return (department != null && !department.isBlank())
                ? issueRepository.findByFacilityIdAndRequestingDepartmentOrderByIssuedAtDesc(tenant, department.trim().toUpperCase())
                : issueRepository.findByFacilityIdOrderByIssuedAtDesc(tenant);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

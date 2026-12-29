package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.RequisitionPriority;
import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.model.supplychain.SupplyChainRequisition;
import com.hospital.backend.repository.supplychain.SupplyChainRequisitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplyChainRequisitionService {

    private final SupplyChainRequisitionRepository requisitionRepository;

    public SupplyChainRequisition createRequisition(String facilityId, SupplyChainRequisition req, String actorUserId, String actorName) {
        String tenant = normalizeFacility(facilityId);
        if (req.getRequestingDepartment() == null || req.getRequestingDepartment().isBlank()) {
            throw new IllegalArgumentException("Requesting department is required");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("At least one requisition line item is required");
        }
        if (req.getBusinessJustification() == null || req.getBusinessJustification().isBlank()) {
            throw new IllegalArgumentException("Business justification is required");
        }

        BigDecimal totalEst = BigDecimal.ZERO;
        for (SupplyChainRequisition.RequisitionLineItem line : req.getItems()) {
            if (line.getRequestedQuantity() == null || line.getRequestedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Requested quantity must be strictly positive");
            }
            if (line.getEstimatedUnitCostLkr() != null) {
                totalEst = totalEst.add(line.getEstimatedUnitCostLkr().multiply(line.getRequestedQuantity()));
            }
        }

        Instant now = Instant.now();
        String reqNumber = (req.getRequisitionNumber() != null && !req.getRequisitionNumber().isBlank())
                ? req.getRequisitionNumber().trim()
                : "REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return requisitionRepository.save(SupplyChainRequisition.builder()
                .facilityId(tenant)
                .requisitionNumber(reqNumber)
                .requestingDepartment(req.getRequestingDepartment().trim())
                .targetLocationId(req.getTargetLocationId())
                .requestedByUserId(actorUserId)
                .requestedByUserName(actorName != null ? actorName : actorUserId)
                .businessJustification(req.getBusinessJustification().trim())
                .requiredByDate(req.getRequiredByDate())
                .priority(req.getPriority() != null ? req.getPriority() : RequisitionPriority.ROUTINE)
                .status(RequisitionStatus.DRAFT)
                .items(req.getItems())
                .totalEstimatedCostLkr(totalEst)
                .approvalHistory(new ArrayList<>())
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public SupplyChainRequisition submitRequisition(String facilityId, String id, String actorUserId, String actorRole) {
        SupplyChainRequisition req = getById(facilityId, id);
        if (req.getStatus() != RequisitionStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT requisitions can be submitted");
        }
        req.setStatus(RequisitionStatus.SUBMITTED);
        req.getApprovalHistory().add(SupplyChainRequisition.ApprovalAuditEvent.builder()
                .stage("SUBMISSION")
                .action("SUBMITTED")
                .actorUserId(actorUserId)
                .actorRole(actorRole)
                .notes("Submitted for approval")
                .occurredAt(Instant.now())
                .build());
        req.setUpdatedAt(Instant.now());
        return requisitionRepository.save(req);
    }

    public SupplyChainRequisition approveRequisition(String facilityId, String id, String actorUserId, String actorRole, String notes) {
        SupplyChainRequisition req = getById(facilityId, id);
        if (req.getStatus() != RequisitionStatus.SUBMITTED) {
            throw new IllegalStateException("Only SUBMITTED requisitions can be approved");
        }
        if (actorUserId != null && actorUserId.equalsIgnoreCase(req.getRequestedByUserId())) {
            throw new SecurityException("Segregation of duties violation: requester cannot approve their own requisition");
        }
        Instant now = Instant.now();
        req.setStatus(RequisitionStatus.APPROVED);
        req.setApprovedByUserId(actorUserId);
        req.setApprovedAt(now);
        req.setUpdatedAt(now);
        req.getApprovalHistory().add(SupplyChainRequisition.ApprovalAuditEvent.builder()
                .stage("FINAL_APPROVAL")
                .action("APPROVED")
                .actorUserId(actorUserId)
                .actorRole(actorRole)
                .notes(notes != null ? notes : "Approved")
                .occurredAt(now)
                .build());
        return requisitionRepository.save(req);
    }

    public SupplyChainRequisition rejectRequisition(String facilityId, String id, String actorUserId, String actorRole, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Rejection reason is required");
        }
        SupplyChainRequisition req = getById(facilityId, id);
        if (req.getStatus() != RequisitionStatus.SUBMITTED) {
            throw new IllegalStateException("Only SUBMITTED requisitions can be rejected");
        }
        Instant now = Instant.now();
        req.setStatus(RequisitionStatus.REJECTED);
        req.setRejectionReason(reason.trim());
        req.setUpdatedAt(now);
        req.getApprovalHistory().add(SupplyChainRequisition.ApprovalAuditEvent.builder()
                .stage("FINAL_APPROVAL")
                .action("REJECTED")
                .actorUserId(actorUserId)
                .actorRole(actorRole)
                .notes(reason.trim())
                .occurredAt(now)
                .build());
        return requisitionRepository.save(req);
    }

    public SupplyChainRequisition getById(String facilityId, String id) {
        String tenant = normalizeFacility(facilityId);
        SupplyChainRequisition req = requisitionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Requisition not found: " + id));
        if (!tenant.equals(req.getFacilityId())) {
            throw new IllegalStateException("Cross-facility requisition access denied");
        }
        return req;
    }

    public List<SupplyChainRequisition> listRequisitions(String facilityId, RequisitionStatus status) {
        String tenant = normalizeFacility(facilityId);
        return status != null
                ? requisitionRepository.findByFacilityIdAndStatusOrderByCreatedAtDesc(tenant, status)
                : requisitionRepository.findByFacilityIdOrderByCreatedAtDesc(tenant);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

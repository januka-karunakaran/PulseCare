package com.hospital.backend.service.impl;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.BatchStatus;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.RequisitionPriority;
import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.PharmacyMedicine;
import com.hospital.backend.model.PharmacyStockBatch;
import com.hospital.backend.model.PurchaseRequisition;
import com.hospital.backend.model.RequisitionItem;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.PharmacyMedicineRepository;
import com.hospital.backend.repository.PharmacyStockBatchRepository;
import com.hospital.backend.repository.PurchaseRequisitionRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.PurchaseRequisitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PurchaseRequisitionServiceImpl implements PurchaseRequisitionService {

    private final PurchaseRequisitionRepository requisitionRepository;
    private final PharmacyMedicineRepository medicineRepository;
    private final PharmacyStockBatchRepository stockBatchRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    @Override
    public RequisitionResponseDTO createRequisition(CreateRequisitionRequest request) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to create purchase requisitions");
        }

        User user = authz.getCurrentUser();
        List<RequisitionItem> validatedItems = buildValidatedItems(request.getItems());
        BigDecimal totalCost = calculateTotalCost(validatedItems);

        String reqNumber = generateRequisitionNumber();
        Instant now = Instant.now();

        PurchaseRequisition pr = PurchaseRequisition.builder()
                .requisitionNumber(reqNumber)
                .requestedByUserId(user != null ? user.getId() : "SYSTEM")
                .requestedByUserName(user != null ? user.getFullName() : "System User")
                .department(request.getDepartment() != null ? request.getDepartment().trim() : "CENTRAL_PHARMACY")
                .status(RequisitionStatus.DRAFT)
                .priority(request.getPriority() != null ? request.getPriority() : RequisitionPriority.ROUTINE)
                .items(validatedItems)
                .totalEstimatedCost(totalCost)
                .justification(request.getJustification() != null ? request.getJustification().trim() : null)
                .createdAt(now)
                .updatedAt(now)
                .build();

        PurchaseRequisition saved = requisitionRepository.save(pr);
        auditService.audit(null, "PurchaseRequisition", saved.getId(),
                ClinicalAuditAction.PURCHASE_REQUISITION_CREATED, "SUCCESS", null,
                "Created purchase requisition " + saved.getRequisitionNumber() + " with " + saved.getItems().size() + " items");
        log.info("Created purchase requisition {} by {}", saved.getRequisitionNumber(), saved.getRequestedByUserId());
        return mapToDTO(saved);
    }

    @Override
    public RequisitionResponseDTO updateRequisition(String id, UpdateRequisitionRequest request) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to update purchase requisitions");
        }

        PurchaseRequisition pr = requisitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase requisition not found with id: " + id));

        if (pr.getStatus() != RequisitionStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT requisitions can be edited. Current status: " + pr.getStatus());
        }

        if (request.getDepartment() != null) {
            pr.setDepartment(request.getDepartment().trim());
        }
        if (request.getPriority() != null) {
            pr.setPriority(request.getPriority());
        }
        if (request.getJustification() != null) {
            pr.setJustification(request.getJustification().trim());
        }
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            List<RequisitionItem> validated = buildValidatedItems(request.getItems());
            pr.setItems(validated);
            pr.setTotalEstimatedCost(calculateTotalCost(validated));
        }

        pr.setUpdatedAt(Instant.now());
        PurchaseRequisition saved = requisitionRepository.save(pr);
        return mapToDTO(saved);
    }

    @Override
    public RequisitionResponseDTO submitRequisition(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to submit purchase requisitions");
        }

        PurchaseRequisition pr = requisitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase requisition not found with id: " + id));

        if (pr.getStatus() != RequisitionStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT requisitions can be submitted. Current status: " + pr.getStatus());
        }

        pr.setStatus(RequisitionStatus.SUBMITTED);
        pr.setUpdatedAt(Instant.now());
        PurchaseRequisition saved = requisitionRepository.save(pr);
        log.info("Submitted purchase requisition {}", saved.getRequisitionNumber());
        return mapToDTO(saved);
    }

    @Override
    public RequisitionResponseDTO approveRequisition(String id, ApproveRequisitionRequest request) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can approve purchase requisitions");
        }

        PurchaseRequisition pr = requisitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase requisition not found with id: " + id));

        if (pr.getStatus() != RequisitionStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED requisitions can be approved. Current status: " + pr.getStatus());
        }

        User approver = authz.getCurrentUser();
        if (approver != null && approver.getId().equals(pr.getRequestedByUserId())) {
            throw new BadRequestException("Segregation of duties: Requestor cannot approve their own purchase requisition");
        }

        // Apply approved quantities if provided, otherwise default approved = requested
        Map<String, Double> approvedMap = request != null && request.getApprovedQuantities() != null ?
                request.getApprovedQuantities() : Collections.emptyMap();

        for (RequisitionItem item : pr.getItems()) {
            if (approvedMap.containsKey(item.getMedicineId())) {
                Double qty = approvedMap.get(item.getMedicineId());
                item.setApprovedQuantity(qty != null && qty >= 0 ? qty : 0.0);
            } else {
                item.setApprovedQuantity(item.getRequestedQuantity());
            }
        }

        pr.setStatus(RequisitionStatus.APPROVED);
        pr.setApprovedByUserId(approver != null ? approver.getId() : "SYSTEM");
        pr.setApprovedAt(Instant.now());
        pr.setUpdatedAt(Instant.now());

        PurchaseRequisition saved = requisitionRepository.save(pr);
        auditService.audit(null, "PurchaseRequisition", saved.getId(),
                ClinicalAuditAction.PURCHASE_REQUISITION_APPROVED, "SUCCESS", null,
                "Approved purchase requisition " + saved.getRequisitionNumber());
        log.info("Approved purchase requisition {} by {}", saved.getRequisitionNumber(), saved.getApprovedByUserId());
        return mapToDTO(saved);
    }

    @Override
    public RequisitionResponseDTO rejectRequisition(String id, RejectRequisitionRequest request) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can reject purchase requisitions");
        }

        PurchaseRequisition pr = requisitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase requisition not found with id: " + id));

        if (pr.getStatus() != RequisitionStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED requisitions can be rejected. Current status: " + pr.getStatus());
        }

        pr.setStatus(RequisitionStatus.REJECTED);
        pr.setRejectionReason(request.getReason().trim());
        pr.setRejectedAt(Instant.now());
        pr.setUpdatedAt(Instant.now());

        PurchaseRequisition saved = requisitionRepository.save(pr);
        auditService.audit(null, "PurchaseRequisition", saved.getId(),
                ClinicalAuditAction.PURCHASE_REQUISITION_REJECTED, "SUCCESS", null,
                "Rejected purchase requisition " + saved.getRequisitionNumber() + ". Reason: " + request.getReason());
        log.warn("Rejected purchase requisition {}. Reason: {}", saved.getRequisitionNumber(), request.getReason());
        return mapToDTO(saved);
    }

    @Override
    public RequisitionResponseDTO cancelRequisition(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to cancel purchase requisitions");
        }

        PurchaseRequisition pr = requisitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase requisition not found with id: " + id));

        if (pr.getStatus() == RequisitionStatus.APPROVED || pr.getStatus() == RequisitionStatus.CONVERTED_TO_PO) {
            throw new BadRequestException("Cannot cancel an APPROVED or CONVERTED requisition. Current status: " + pr.getStatus());
        }

        pr.setStatus(RequisitionStatus.CANCELLED);
        pr.setUpdatedAt(Instant.now());
        PurchaseRequisition saved = requisitionRepository.save(pr);
        return mapToDTO(saved);
    }

    @Override
    public RequisitionResponseDTO getRequisitionById(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view purchase requisitions");
        }

        PurchaseRequisition pr = requisitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase requisition not found with id: " + id));
        return mapToDTO(pr);
    }

    @Override
    public Page<RequisitionResponseDTO> listRequisitions(RequisitionStatus status, Pageable pageable) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view purchase requisitions");
        }

        if (status != null) {
            return requisitionRepository.findByStatus(status, pageable).map(this::mapToDTO);
        } else {
            return requisitionRepository.findAll(pageable).map(this::mapToDTO);
        }
    }

    @Override
    public List<ReorderRecommendationDTO> getReorderRecommendations() {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view procurement reorder recommendations");
        }

        List<PharmacyMedicine> medicines = medicineRepository.findAll();
        List<ReorderRecommendationDTO> recommendations = new ArrayList<>();

        for (PharmacyMedicine med : medicines) {
            if (!med.isActive() || med.getReorderLevel() == null || med.getReorderLevel() <= 0) {
                continue;
            }

            // Sum available stock across batches for this medicine
            List<PharmacyStockBatch> activeBatches = stockBatchRepository.findByMedicineIdAndStatus(med.getId(), BatchStatus.AVAILABLE);
            double currentStock = activeBatches.stream()
                    .mapToDouble(b -> b.getQuantityAvailable() != null ? b.getQuantityAvailable() : 0.0)
                    .sum();

            if (currentStock <= med.getReorderLevel()) {
                double suggested = Math.max(10.0, (med.getReorderLevel() * 2) - currentStock);
                String urgency = currentStock == 0 ? "CRITICAL_OUT_OF_STOCK" :
                        (currentStock < med.getReorderLevel() * 0.5 ? "HIGH" : "MEDIUM");

                recommendations.add(ReorderRecommendationDTO.builder()
                        .medicineId(med.getId())
                        .medicineCode(med.getMedicineCode())
                        .genericName(med.getGenericName())
                        .brandName(med.getBrandName())
                        .dispensingUnit(med.getDispensingUnit())
                        .currentStock(currentStock)
                        .reorderLevel(med.getReorderLevel())
                        .suggestedOrderQuantity(suggested)
                        .estimatedUnitCost(BigDecimal.ZERO)
                        .urgency(urgency)
                        .build());
            }
        }

        // Sort by urgency: CRITICAL first, then HIGH, then MEDIUM
        recommendations.sort(Comparator.comparingInt(r -> {
            switch (r.getUrgency()) {
                case "CRITICAL_OUT_OF_STOCK": return 0;
                case "HIGH": return 1;
                default: return 2;
            }
        }));

        return recommendations;
    }

    private List<RequisitionItem> buildValidatedItems(List<RequisitionItemDTO> itemDTOs) {
        List<RequisitionItem> items = new ArrayList<>();
        for (RequisitionItemDTO dto : itemDTOs) {
            PharmacyMedicine med = medicineRepository.findById(dto.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + dto.getMedicineId()));

            BigDecimal unitCost = dto.getEstimatedUnitCost() != null ?
                    dto.getEstimatedUnitCost().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal lineTotal = unitCost.multiply(BigDecimal.valueOf(dto.getRequestedQuantity())).setScale(2, RoundingMode.HALF_UP);

            items.add(RequisitionItem.builder()
                    .medicineId(med.getId())
                    .medicineCode(med.getMedicineCode())
                    .medicineName(med.getGenericName() + (med.getBrandName() != null ? " (" + med.getBrandName() + ")" : ""))
                    .unit(med.getDispensingUnit())
                    .requestedQuantity(dto.getRequestedQuantity())
                    .approvedQuantity(dto.getRequestedQuantity())
                    .estimatedUnitCost(unitCost)
                    .totalEstimatedCost(lineTotal)
                    .suggestedSupplierId(dto.getSuggestedSupplierId())
                    .notes(dto.getNotes())
                    .build());
        }
        return items;
    }

    private BigDecimal calculateTotalCost(List<RequisitionItem> items) {
        return items.stream()
                .map(RequisitionItem::getTotalEstimatedCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private synchronized String generateRequisitionNumber() {
        int year = Year.now().getValue();
        long count = requisitionRepository.count() + 1;
        return String.format("REQ-%d-%05d", year, count);
    }

    private RequisitionResponseDTO mapToDTO(PurchaseRequisition pr) {
        List<RequisitionItemDTO> itemDTOs = pr.getItems().stream().map(i -> RequisitionItemDTO.builder()
                .medicineId(i.getMedicineId())
                .medicineCode(i.getMedicineCode())
                .medicineName(i.getMedicineName())
                .unit(i.getUnit())
                .requestedQuantity(i.getRequestedQuantity())
                .approvedQuantity(i.getApprovedQuantity())
                .estimatedUnitCost(i.getEstimatedUnitCost())
                .totalEstimatedCost(i.getTotalEstimatedCost())
                .suggestedSupplierId(i.getSuggestedSupplierId())
                .notes(i.getNotes())
                .build()).collect(Collectors.toList());

        return RequisitionResponseDTO.builder()
                .id(pr.getId())
                .requisitionNumber(pr.getRequisitionNumber())
                .requestedByUserId(pr.getRequestedByUserId())
                .requestedByUserName(pr.getRequestedByUserName())
                .department(pr.getDepartment())
                .status(pr.getStatus())
                .priority(pr.getPriority())
                .items(itemDTOs)
                .totalEstimatedCost(pr.getTotalEstimatedCost())
                .justification(pr.getJustification())
                .approvedByUserId(pr.getApprovedByUserId())
                .approvedAt(pr.getApprovedAt())
                .rejectionReason(pr.getRejectionReason())
                .rejectedAt(pr.getRejectedAt())
                .createdAt(pr.getCreatedAt())
                .updatedAt(pr.getUpdatedAt())
                .version(pr.getVersion())
                .build();
    }
}

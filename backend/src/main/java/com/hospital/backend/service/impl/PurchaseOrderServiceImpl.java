package com.hospital.backend.service.impl;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.PharmacyMedicineRepository;
import com.hospital.backend.repository.PurchaseOrderRepository;
import com.hospital.backend.repository.PurchaseRequisitionRepository;
import com.hospital.backend.repository.SupplierRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.PurchaseOrderService;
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
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository poRepository;
    private final SupplierRepository supplierRepository;
    private final PharmacyMedicineRepository medicineRepository;
    private final PurchaseRequisitionRepository requisitionRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    @Override
    public PurchaseOrderResponseDTO createPurchaseOrder(CreatePurchaseOrderRequest request) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to create purchase orders");
        }

        Supplier supplier = validateAndGetActiveSupplier(request.getSupplierId());
        User user = authz.getCurrentUser();

        // If linked to requisition, validate status
        PurchaseRequisition req = null;
        if (request.getRequisitionId() != null && !request.getRequisitionId().isBlank()) {
            req = requisitionRepository.findById(request.getRequisitionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Linked requisition not found: " + request.getRequisitionId()));
            if (req.getStatus() != RequisitionStatus.APPROVED) {
                throw new BadRequestException("Can only generate purchase order from an APPROVED requisition. Current: " + req.getStatus());
            }
        }

        List<PurchaseOrderItem> validatedItems = buildValidatedItems(request.getItems());
        Totals totals = calculateTotals(validatedItems, request.getShippingCost());

        String poNumber = generatePoNumber();
        Instant now = Instant.now();

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber(poNumber)
                .requisitionId(req != null ? req.getId() : null)
                .supplierId(supplier.getId())
                .supplierCode(supplier.getSupplierCode())
                .supplierName(supplier.getName())
                .currency(request.getCurrency() != null ? request.getCurrency().trim().toUpperCase() : "LKR")
                .status(PurchaseOrderStatus.DRAFT)
                .items(validatedItems)
                .subtotal(totals.subtotal)
                .taxTotal(totals.taxTotal)
                .discountTotal(totals.discountTotal)
                .shippingCost(totals.shippingCost)
                .grandTotal(totals.grandTotal)
                .expectedDeliveryDate(request.getExpectedDeliveryDate())
                .paymentTerms(request.getPaymentTerms() != null ? request.getPaymentTerms().trim() : supplier.getPaymentTermsDays() + " days net")
                .shippingAddress(request.getShippingAddress() != null ? request.getShippingAddress().trim() : "Main Hospital Pharmacy Stores, Colombo")
                .billingAddress(request.getBillingAddress() != null ? request.getBillingAddress().trim() : "Hospital Accounts Dept, Colombo")
                .notes(request.getNotes() != null ? request.getNotes().trim() : null)
                .createdByUserId(user != null ? user.getId() : "SYSTEM")
                .createdByUserName(user != null ? user.getFullName() : "System User")
                .createdAt(now)
                .updatedAt(now)
                .build();

        PurchaseOrder saved = poRepository.save(po);

        if (req != null) {
            req.setStatus(RequisitionStatus.CONVERTED_TO_PO);
            req.setUpdatedAt(now);
            requisitionRepository.save(req);
        }

        auditService.audit(null, "PurchaseOrder", saved.getId(),
                ClinicalAuditAction.PURCHASE_ORDER_CREATED, "SUCCESS", null,
                "Created PO " + saved.getPoNumber() + " for supplier " + saved.getSupplierName() + ", total: " + saved.getGrandTotal());
        log.info("Created PO {} for supplier {}", saved.getPoNumber(), saved.getSupplierCode());
        return mapToDTO(saved);
    }

    @Override
    public PurchaseOrderResponseDTO createPurchaseOrderFromRequisition(String requisitionId, String supplierId) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to generate purchase order");
        }

        PurchaseRequisition req = requisitionRepository.findById(requisitionId)
                .orElseThrow(() -> new ResourceNotFoundException("Requisition not found with id: " + requisitionId));

        if (req.getStatus() != RequisitionStatus.APPROVED) {
            throw new BadRequestException("Requisition must be in APPROVED status. Current status: " + req.getStatus());
        }

        List<PurchaseOrderItemDTO> itemDTOs = req.getItems().stream().map(i -> PurchaseOrderItemDTO.builder()
                .medicineId(i.getMedicineId())
                .medicineCode(i.getMedicineCode())
                .medicineName(i.getMedicineName())
                .unit(i.getUnit())
                .orderedQuantity(i.getApprovedQuantity() != null ? i.getApprovedQuantity() : i.getRequestedQuantity())
                .agreedUnitCost(i.getEstimatedUnitCost())
                .discountPercent(BigDecimal.ZERO)
                .taxPercent(BigDecimal.ZERO)
                .build()).collect(Collectors.toList());

        CreatePurchaseOrderRequest reqDTO = CreatePurchaseOrderRequest.builder()
                .requisitionId(req.getId())
                .supplierId(supplierId)
                .items(itemDTOs)
                .notes("Generated from Requisition " + req.getRequisitionNumber())
                .build();

        return createPurchaseOrder(reqDTO);
    }

    @Override
    public PurchaseOrderResponseDTO updatePurchaseOrder(String id, UpdatePurchaseOrderRequest request) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to update purchase order");
        }

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));

        if (po.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT purchase orders can be modified. Current status: " + po.getStatus());
        }

        if (request.getSupplierId() != null && !request.getSupplierId().equals(po.getSupplierId())) {
            Supplier supplier = validateAndGetActiveSupplier(request.getSupplierId());
            po.setSupplierId(supplier.getId());
            po.setSupplierCode(supplier.getSupplierCode());
            po.setSupplierName(supplier.getName());
        }

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            List<PurchaseOrderItem> validatedItems = buildValidatedItems(request.getItems());
            po.setItems(validatedItems);
            Totals totals = calculateTotals(validatedItems, request.getShippingCost() != null ? request.getShippingCost() : po.getShippingCost());
            po.setSubtotal(totals.subtotal);
            po.setTaxTotal(totals.taxTotal);
            po.setDiscountTotal(totals.discountTotal);
            po.setShippingCost(totals.shippingCost);
            po.setGrandTotal(totals.grandTotal);
        }

        if (request.getExpectedDeliveryDate() != null) {
            po.setExpectedDeliveryDate(request.getExpectedDeliveryDate());
        }
        if (request.getPaymentTerms() != null) {
            po.setPaymentTerms(request.getPaymentTerms().trim());
        }
        if (request.getShippingAddress() != null) {
            po.setShippingAddress(request.getShippingAddress().trim());
        }
        if (request.getNotes() != null) {
            po.setNotes(request.getNotes().trim());
        }

        po.setUpdatedAt(Instant.now());
        PurchaseOrder saved = poRepository.save(po);
        return mapToDTO(saved);
    }

    @Override
    public PurchaseOrderResponseDTO submitPurchaseOrder(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to submit purchase order");
        }

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));

        if (po.getStatus() != PurchaseOrderStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT purchase orders can be submitted. Current status: " + po.getStatus());
        }

        // Re-validate supplier status before submission
        validateAndGetActiveSupplier(po.getSupplierId());

        po.setStatus(PurchaseOrderStatus.SUBMITTED);
        po.setUpdatedAt(Instant.now());
        PurchaseOrder saved = poRepository.save(po);
        log.info("Submitted purchase order {}", saved.getPoNumber());
        return mapToDTO(saved);
    }

    @Override
    public PurchaseOrderResponseDTO approvePurchaseOrder(String id) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can approve purchase orders");
        }

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));

        if (po.getStatus() != PurchaseOrderStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED purchase orders can be approved. Current status: " + po.getStatus());
        }

        User approver = authz.getCurrentUser();
        po.setStatus(PurchaseOrderStatus.APPROVED);
        po.setApprovedByUserId(approver != null ? approver.getId() : "SYSTEM");
        po.setApprovedAt(Instant.now());
        po.setUpdatedAt(Instant.now());

        PurchaseOrder saved = poRepository.save(po);
        auditService.audit(null, "PurchaseOrder", saved.getId(),
                ClinicalAuditAction.PURCHASE_ORDER_APPROVED, "SUCCESS", null,
                "Approved PO " + saved.getPoNumber() + " with grand total: " + saved.getGrandTotal());
        log.info("Approved PO {} by {}", saved.getPoNumber(), saved.getApprovedByUserId());
        return mapToDTO(saved);
    }

    @Override
    public PurchaseOrderResponseDTO rejectPurchaseOrder(String id, String reason) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can reject purchase orders");
        }

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));

        if (po.getStatus() != PurchaseOrderStatus.SUBMITTED) {
            throw new BadRequestException("Only SUBMITTED purchase orders can be rejected. Current status: " + po.getStatus());
        }

        po.setStatus(PurchaseOrderStatus.REJECTED);
        po.setCancellationReason(reason != null ? reason.trim() : "Rejected by approver");
        po.setCancelledAt(Instant.now());
        po.setUpdatedAt(Instant.now());

        PurchaseOrder saved = poRepository.save(po);
        return mapToDTO(saved);
    }

    @Override
    public PurchaseOrderResponseDTO amendPurchaseOrder(String id, AmendPurchaseOrderRequest request) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Only Administrators can amend an approved purchase order");
        }

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));

        if (po.getStatus() != PurchaseOrderStatus.APPROVED && po.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new BadRequestException("Can only amend APPROVED or PARTIALLY_RECEIVED purchase orders. Current: " + po.getStatus());
        }

        List<PurchaseOrderItem> validatedItems = buildValidatedItems(request.getItems());
        Totals totals = calculateTotals(validatedItems, request.getShippingCost() != null ? request.getShippingCost() : po.getShippingCost());

        po.setItems(validatedItems);
        po.setSubtotal(totals.subtotal);
        po.setTaxTotal(totals.taxTotal);
        po.setDiscountTotal(totals.discountTotal);
        po.setShippingCost(totals.shippingCost);
        po.setGrandTotal(totals.grandTotal);
        po.setAmendmentNumber(po.getAmendmentNumber() + 1);
        po.setNotes((po.getNotes() != null ? po.getNotes() + "\n" : "") +
                "[Amendment #" + po.getAmendmentNumber() + "]: " + request.getAmendmentReason());
        po.setUpdatedAt(Instant.now());

        PurchaseOrder saved = poRepository.save(po);
        auditService.audit(null, "PurchaseOrder", saved.getId(),
                ClinicalAuditAction.PURCHASE_ORDER_APPROVED, "SUCCESS", null,
                "Amended PO " + saved.getPoNumber() + " (Version " + saved.getAmendmentNumber() + "). Reason: " + request.getAmendmentReason());
        log.info("Amended PO {} to version {}", saved.getPoNumber(), saved.getAmendmentNumber());
        return mapToDTO(saved);
    }

    @Override
    public PurchaseOrderResponseDTO cancelPurchaseOrder(String id, String reason) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to cancel purchase order");
        }

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));

        if (po.getStatus() == PurchaseOrderStatus.RECEIVED || po.getStatus() == PurchaseOrderStatus.CLOSED) {
            throw new BadRequestException("Cannot cancel a completed purchase order");
        }

        User user = authz.getCurrentUser();
        po.setStatus(PurchaseOrderStatus.CANCELLED);
        po.setCancelledByUserId(user != null ? user.getId() : "SYSTEM");
        po.setCancelledAt(Instant.now());
        po.setCancellationReason(reason != null ? reason.trim() : "Cancelled by user");
        po.setUpdatedAt(Instant.now());

        PurchaseOrder saved = poRepository.save(po);
        auditService.audit(null, "PurchaseOrder", saved.getId(),
                ClinicalAuditAction.PURCHASE_ORDER_CANCELLED, "SUCCESS", null,
                "Cancelled PO " + saved.getPoNumber() + ". Reason: " + po.getCancellationReason());
        log.info("Cancelled PO {}", saved.getPoNumber());
        return mapToDTO(saved);
    }

    @Override
    public PurchaseOrderResponseDTO getPurchaseOrderById(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view purchase orders");
        }

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + id));
        return mapToDTO(po);
    }

    @Override
    public PurchaseOrderResponseDTO getPurchaseOrderByNumber(String poNumber) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view purchase orders");
        }

        PurchaseOrder po = poRepository.findByPoNumber(poNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with number: " + poNumber));
        return mapToDTO(po);
    }

    @Override
    public Page<PurchaseOrderResponseDTO> listPurchaseOrders(PurchaseOrderStatus status, String supplierId, String search, Pageable pageable) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view purchase orders");
        }

        if (search != null && !search.isBlank()) {
            return poRepository.searchPurchaseOrders(status, supplierId, search.trim(), pageable).map(this::mapToDTO);
        } else if (supplierId != null) {
            return poRepository.findBySupplierId(supplierId, pageable).map(this::mapToDTO);
        } else if (status != null) {
            return poRepository.findByStatus(status, pageable).map(this::mapToDTO);
        } else {
            return poRepository.findAll(pageable).map(this::mapToDTO);
        }
    }

    private Supplier validateAndGetActiveSupplier(String supplierId) {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + supplierId));

        if (supplier.getStatus() != SupplierStatus.APPROVED) {
            throw new BadRequestException("Cannot create or submit purchase orders for supplier in status "
                    + supplier.getStatus() + ". Only APPROVED suppliers are eligible.");
        }
        return supplier;
    }

    private List<PurchaseOrderItem> buildValidatedItems(List<PurchaseOrderItemDTO> itemDTOs) {
        List<PurchaseOrderItem> items = new ArrayList<>();
        for (PurchaseOrderItemDTO dto : itemDTOs) {
            PharmacyMedicine med = medicineRepository.findById(dto.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + dto.getMedicineId()));

            BigDecimal unitCost = dto.getAgreedUnitCost().setScale(2, ROUNDING);
            BigDecimal qty = BigDecimal.valueOf(dto.getOrderedQuantity());
            BigDecimal grossLine = unitCost.multiply(qty).setScale(2, ROUNDING);

            BigDecimal discountPct = dto.getDiscountPercent() != null ? dto.getDiscountPercent() : BigDecimal.ZERO;
            BigDecimal discountAmt = grossLine.multiply(discountPct).divide(BigDecimal.valueOf(100), 2, ROUNDING);
            BigDecimal netLine = grossLine.subtract(discountAmt);

            BigDecimal taxPct = dto.getTaxPercent() != null ? dto.getTaxPercent() : BigDecimal.ZERO;
            BigDecimal taxAmt = netLine.multiply(taxPct).divide(BigDecimal.valueOf(100), 2, ROUNDING);
            BigDecimal lineTotal = netLine.add(taxAmt);

            items.add(PurchaseOrderItem.builder()
                    .lineItemId(dto.getLineItemId() != null ? dto.getLineItemId() : UUID.randomUUID().toString())
                    .medicineId(med.getId())
                    .medicineCode(med.getMedicineCode())
                    .medicineName(med.getGenericName() + (med.getBrandName() != null ? " (" + med.getBrandName() + ")" : ""))
                    .unit(med.getDispensingUnit())
                    .orderedQuantity(dto.getOrderedQuantity())
                    .receivedQuantity(0.0)
                    .remainingQuantity(dto.getOrderedQuantity())
                    .agreedUnitCost(unitCost)
                    .discountPercent(discountPct)
                    .taxPercent(taxPct)
                    .lineSubtotal(netLine)
                    .lineTaxAmount(taxAmt)
                    .lineTotal(lineTotal)
                    .expectedDeliveryDate(dto.getExpectedDeliveryDate())
                    .build());
        }
        return items;
    }

    private record Totals(BigDecimal subtotal, BigDecimal taxTotal, BigDecimal discountTotal, BigDecimal shippingCost, BigDecimal grandTotal) {}

    private Totals calculateTotals(List<PurchaseOrderItem> items, BigDecimal optionalShipping) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;
        BigDecimal discountTotal = BigDecimal.ZERO;

        for (PurchaseOrderItem i : items) {
            subtotal = subtotal.add(i.getLineSubtotal() != null ? i.getLineSubtotal() : BigDecimal.ZERO);
            taxTotal = taxTotal.add(i.getLineTaxAmount() != null ? i.getLineTaxAmount() : BigDecimal.ZERO);
        }

        BigDecimal shipping = optionalShipping != null ? optionalShipping.setScale(2, ROUNDING) : BigDecimal.ZERO;
        BigDecimal grandTotal = subtotal.add(taxTotal).add(shipping).setScale(2, ROUNDING);

        return new Totals(subtotal.setScale(2, ROUNDING), taxTotal.setScale(2, ROUNDING),
                discountTotal.setScale(2, ROUNDING), shipping, grandTotal);
    }

    private synchronized String generatePoNumber() {
        int year = Year.now().getValue();
        long count = poRepository.count() + 1;
        return String.format("PO-%d-%05d", year, count);
    }

    private PurchaseOrderResponseDTO mapToDTO(PurchaseOrder po) {
        List<PurchaseOrderItemDTO> itemDTOs = po.getItems().stream().map(i -> PurchaseOrderItemDTO.builder()
                .lineItemId(i.getLineItemId())
                .medicineId(i.getMedicineId())
                .medicineCode(i.getMedicineCode())
                .medicineName(i.getMedicineName())
                .unit(i.getUnit())
                .orderedQuantity(i.getOrderedQuantity())
                .receivedQuantity(i.getReceivedQuantity())
                .remainingQuantity(i.getRemainingQuantity())
                .agreedUnitCost(i.getAgreedUnitCost())
                .discountPercent(i.getDiscountPercent())
                .taxPercent(i.getTaxPercent())
                .lineSubtotal(i.getLineSubtotal())
                .lineTaxAmount(i.getLineTaxAmount())
                .lineTotal(i.getLineTotal())
                .expectedDeliveryDate(i.getExpectedDeliveryDate())
                .build()).collect(Collectors.toList());

        return PurchaseOrderResponseDTO.builder()
                .id(po.getId())
                .poNumber(po.getPoNumber())
                .requisitionId(po.getRequisitionId())
                .supplierId(po.getSupplierId())
                .supplierCode(po.getSupplierCode())
                .supplierName(po.getSupplierName())
                .currency(po.getCurrency())
                .status(po.getStatus())
                .items(itemDTOs)
                .subtotal(po.getSubtotal())
                .taxTotal(po.getTaxTotal())
                .discountTotal(po.getDiscountTotal())
                .shippingCost(po.getShippingCost())
                .grandTotal(po.getGrandTotal())
                .expectedDeliveryDate(po.getExpectedDeliveryDate())
                .paymentTerms(po.getPaymentTerms())
                .shippingAddress(po.getShippingAddress())
                .billingAddress(po.getBillingAddress())
                .notes(po.getNotes())
                .amendmentNumber(po.getAmendmentNumber())
                .createdByUserId(po.getCreatedByUserId())
                .createdByUserName(po.getCreatedByUserName())
                .approvedByUserId(po.getApprovedByUserId())
                .approvedAt(po.getApprovedAt())
                .cancelledByUserId(po.getCancelledByUserId())
                .cancelledAt(po.getCancelledAt())
                .cancellationReason(po.getCancellationReason())
                .createdAt(po.getCreatedAt())
                .updatedAt(po.getUpdatedAt())
                .version(po.getVersion())
                .build();
    }
}

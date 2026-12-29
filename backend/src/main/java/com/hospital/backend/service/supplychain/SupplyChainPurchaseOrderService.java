package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplyChainPurchaseOrderService {

    private final SupplyChainPurchaseOrderRepository poRepository;

    public SupplyChainPurchaseOrder createPurchaseOrder(String facilityId, SupplyChainPurchaseOrder req, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        if (req.getSupplierId() == null || req.getSupplierId().isBlank()) {
            throw new IllegalArgumentException("Supplier ID is required");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("Purchase order must contain at least one line item");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal taxTotal = BigDecimal.ZERO;
        for (SupplyChainPurchaseOrder.PurchaseOrderLine line : req.getItems()) {
            if (line.getOrderedQuantity() == null || line.getOrderedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Ordered quantity must be strictly positive");
            }
            if (line.getAgreedUnitPriceLkr() == null || line.getAgreedUnitPriceLkr().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Agreed unit price must be strictly positive");
            }
            if (line.getReceivedQuantity() == null) {
                line.setReceivedQuantity(BigDecimal.ZERO);
            }
            BigDecimal lineNet = line.getAgreedUnitPriceLkr().multiply(line.getOrderedQuantity());
            BigDecimal taxRate = line.getTaxRatePercent() != null ? line.getTaxRatePercent() : BigDecimal.ZERO;
            BigDecimal lineTax = lineNet.multiply(taxRate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            line.setLineTotalLkr(lineNet.add(lineTax));
            subtotal = subtotal.add(lineNet);
            taxTotal = taxTotal.add(lineTax);
        }

        Instant now = Instant.now();
        String poNumber = (req.getPoNumber() != null && !req.getPoNumber().isBlank())
                ? req.getPoNumber().trim()
                : "PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        List<SupplyChainPurchaseOrder.PoAuditEvent> history = new ArrayList<>();
        history.add(SupplyChainPurchaseOrder.PoAuditEvent.builder()
                .action("CREATED")
                .actorUserId(actorUserId)
                .notes("Draft purchase order created")
                .occurredAt(now)
                .build());

        return poRepository.save(SupplyChainPurchaseOrder.builder()
                .facilityId(tenant)
                .poNumber(poNumber)
                .requisitionId(req.getRequisitionId())
                .supplierId(req.getSupplierId())
                .supplierCode(req.getSupplierCode())
                .supplierName(req.getSupplierName())
                .targetLocationId(req.getTargetLocationId())
                .currency(req.getCurrency() != null ? req.getCurrency() : "LKR")
                .status(PurchaseOrderStatus.DRAFT)
                .items(req.getItems())
                .subtotalLkr(subtotal)
                .taxTotalLkr(taxTotal)
                .grandTotalLkr(subtotal.add(taxTotal))
                .expectedDeliveryDate(req.getExpectedDeliveryDate())
                .deliveryAddress(req.getDeliveryAddress())
                .notes(req.getNotes())
                .supplierDispatchStatus("NOT_CONFIGURED")
                .history(history)
                .createdByUserId(actorUserId)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public SupplyChainPurchaseOrder getById(String facilityId, String id) {
        String tenant = normalizeFacility(facilityId);
        SupplyChainPurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Purchase order not found: " + id));
        if (!tenant.equals(po.getFacilityId())) {
            throw new IllegalStateException("Cross-facility purchase order access denied");
        }
        return po;
    }

    public List<SupplyChainPurchaseOrder> list(String facilityId, PurchaseOrderStatus status) {
        String tenant = normalizeFacility(facilityId);
        return status != null
                ? poRepository.findByFacilityIdAndStatusOrderByCreatedAtDesc(tenant, status)
                : poRepository.findByFacilityIdOrderByCreatedAtDesc(tenant);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.GoodsReceiptStatus;
import com.hospital.backend.enums.InspectionOutcome;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainGoodsReceiptRepository;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplyChainGoodsReceiptService {

    private final SupplyChainGoodsReceiptRepository grnRepository;
    private final SupplyChainPurchaseOrderRepository poRepository;

    public SupplyChainGoodsReceipt recordReceipt(String facilityId, SupplyChainGoodsReceipt req, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        if (req.getPurchaseOrderId() == null || req.getPurchaseOrderId().isBlank()) {
            throw new IllegalArgumentException("Purchase order ID is required");
        }
        if (req.getLines() == null || req.getLines().isEmpty()) {
            throw new IllegalArgumentException("At least one received line is required");
        }
        if (req.getIdempotencyKey() != null && !req.getIdempotencyKey().isBlank()) {
            var dup = grnRepository.findByFacilityIdAndIdempotencyKey(tenant, req.getIdempotencyKey().trim());
            if (dup.isPresent()) {
                return dup.get();
            }
        }

        SupplyChainPurchaseOrder po = poRepository.findById(req.getPurchaseOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Purchase order not found: " + req.getPurchaseOrderId()));
        if (!tenant.equals(po.getFacilityId())) {
            throw new IllegalStateException("Cross-facility PO receipt denied");
        }
        if (po.getStatus() != PurchaseOrderStatus.APPROVED && po.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new IllegalStateException("PO must be APPROVED or PARTIALLY_RECEIVED to receive goods, was: " + po.getStatus());
        }

        for (SupplyChainGoodsReceipt.GoodsReceiptLine line : req.getLines()) {
            if (line.getReceivedQuantity() == null || line.getReceivedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Received quantity must be strictly positive");
            }
        }

        String grnNumber = (req.getReceiptNumber() != null && !req.getReceiptNumber().isBlank())
                ? req.getReceiptNumber().trim()
                : "GRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return grnRepository.save(SupplyChainGoodsReceipt.builder()
                .facilityId(tenant)
                .receiptNumber(grnNumber)
                .purchaseOrderId(po.getId())
                .poNumber(po.getPoNumber())
                .supplierId(po.getSupplierId())
                .supplierDeliveryRef(req.getSupplierDeliveryRef())
                .receivingLocationId(req.getReceivingLocationId() != null ? req.getReceivingLocationId() : po.getTargetLocationId())
                .receivedByUserId(actorUserId)
                .receivedAt(Instant.now())
                .status(GoodsReceiptStatus.RECEIVED)
                .lines(req.getLines())
                .postedToStock(false)
                .idempotencyKey(req.getIdempotencyKey() != null ? req.getIdempotencyKey().trim() : null)
                .build());
    }

    public SupplyChainGoodsReceipt inspectReceipt(
            String facilityId,
            String id,
            List<SupplyChainGoodsReceipt.GoodsReceiptLine> inspectedLines,
            String inspectionNotes,
            String actorUserId) {
        SupplyChainGoodsReceipt grn = getById(facilityId, id);
        if (grn.isPostedToStock()) {
            throw new IllegalStateException("Cannot re-inspect a receipt already posted to stock");
        }
        if (inspectedLines == null || inspectedLines.size() != grn.getLines().size()) {
            throw new IllegalArgumentException("Inspected lines must match receipt lines");
        }
        boolean anyAccepted = false;
        for (int i = 0; i < grn.getLines().size(); i++) {
            SupplyChainGoodsReceipt.GoodsReceiptLine original = grn.getLines().get(i);
            SupplyChainGoodsReceipt.GoodsReceiptLine inspected = inspectedLines.get(i);
            BigDecimal acc = inspected.getAcceptedQuantity() != null ? inspected.getAcceptedQuantity() : BigDecimal.ZERO;
            BigDecimal rej = inspected.getRejectedQuantity() != null ? inspected.getRejectedQuantity() : BigDecimal.ZERO;
            BigDecimal dmg = inspected.getDamagedQuantity() != null ? inspected.getDamagedQuantity() : BigDecimal.ZERO;
            if (acc.compareTo(BigDecimal.ZERO) < 0 || rej.compareTo(BigDecimal.ZERO) < 0 || dmg.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Inspection quantities cannot be negative");
            }
            if (acc.add(rej).add(dmg).compareTo(original.getReceivedQuantity()) != 0) {
                throw new IllegalArgumentException("Accepted + rejected + damaged must equal receivedQuantity for item " + original.getItemId());
            }
            original.setAcceptedQuantity(acc);
            original.setRejectedQuantity(rej);
            original.setDamagedQuantity(dmg);
            original.setDiscrepancyNotes(inspected.getDiscrepancyNotes());
            if (acc.compareTo(BigDecimal.ZERO) > 0) anyAccepted = true;
            if (rej.compareTo(BigDecimal.ZERO) == 0 && dmg.compareTo(BigDecimal.ZERO) == 0) {
                original.setInspectionOutcome(InspectionOutcome.PASSED);
            } else if (acc.compareTo(BigDecimal.ZERO) == 0) {
                original.setInspectionOutcome(InspectionOutcome.FAILED);
            } else {
                original.setInspectionOutcome(InspectionOutcome.QUARANTINED);
            }
        }
        grn.setInspectionNotes(inspectionNotes);
        grn.setInspectedByUserId(actorUserId);
        grn.setInspectedAt(Instant.now());
        grn.setStatus(anyAccepted ? GoodsReceiptStatus.VERIFIED : GoodsReceiptStatus.REJECTED);
        return grnRepository.save(grn);
    }

    public SupplyChainGoodsReceipt getById(String facilityId, String id) {
        String tenant = normalizeFacility(facilityId);
        SupplyChainGoodsReceipt grn = grnRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Goods receipt not found: " + id));
        if (!tenant.equals(grn.getFacilityId())) {
            throw new IllegalStateException("Cross-facility goods receipt access denied");
        }
        return grn;
    }

    public List<SupplyChainGoodsReceipt> list(String facilityId) {
        return grnRepository.findByFacilityIdOrderByReceivedAtDesc(normalizeFacility(facilityId));
    }

    protected String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.GoodsReceiptStatus;
import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.SupplyChainBatch;
import com.hospital.backend.model.supplychain.SupplyChainGoodsReceipt;
import com.hospital.backend.model.supplychain.SupplyChainPurchaseOrder;
import com.hospital.backend.repository.supplychain.SupplyChainGoodsReceiptRepository;
import com.hospital.backend.repository.supplychain.SupplyChainPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SupplyChainGoodsPostingService {

    private final SupplyChainGoodsReceiptRepository grnRepository;
    private final SupplyChainPurchaseOrderRepository poRepository;
    private final SupplyChainBatchService batchService;
    private final StockLedgerService ledgerService;

    public SupplyChainGoodsReceipt postVerifiedReceiptToStock(
            String facilityId,
            String receiptId,
            String supplierInvoiceRef,
            BigDecimal invoiceTotalLkr,
            String actorUserId,
            String actorRole) {
        String tenant = (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
        SupplyChainGoodsReceipt grn = grnRepository.findById(receiptId)
                .orElseThrow(() -> new IllegalArgumentException("Goods receipt not found: " + receiptId));
        if (!tenant.equals(grn.getFacilityId())) {
            throw new IllegalStateException("Cross-facility receipt posting denied");
        }
        if (grn.isPostedToStock()) {
            return grn;
        }
        if (grn.getStatus() != GoodsReceiptStatus.VERIFIED) {
            throw new IllegalStateException("Receipt must be VERIFIED before posting to stock, was: " + grn.getStatus());
        }

        SupplyChainPurchaseOrder po = poRepository.findById(grn.getPurchaseOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Purchase order not found: " + grn.getPurchaseOrderId()));

        BigDecimal acceptedValueLkr = BigDecimal.ZERO;
        for (SupplyChainGoodsReceipt.GoodsReceiptLine line : grn.getLines()) {
            if (line.getAcceptedQuantity() == null || line.getAcceptedQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            String batchNum = (line.getBatchNumber() != null && !line.getBatchNumber().isBlank())
                    ? line.getBatchNumber().trim()
                    : grn.getReceiptNumber() + "-" + line.getItemId();

            SupplyChainBatch batch = batchService.registerBatch(tenant, SupplyChainBatch.builder()
                    .itemId(line.getItemId())
                    .sku(line.getSku())
                    .locationId(grn.getReceivingLocationId())
                    .batchNumber(batchNum)
                    .supplierId(grn.getSupplierId())
                    .supplierReference(grn.getSupplierDeliveryRef())
                    .manufacturingDate(line.getManufacturingDate())
                    .expiryDate(line.getExpiryDate())
                    .receivedQuantity(line.getAcceptedQuantity())
                    .unitCostLkr(line.getUnitCostLkr() != null ? line.getUnitCostLkr() : BigDecimal.ZERO)
                    .build());

            BigDecimal unitCost = line.getUnitCostLkr() != null ? line.getUnitCostLkr() : BigDecimal.ZERO;
            ledgerService.recordMovement(
                    tenant,
                    line.getItemId(),
                    line.getSku(),
                    grn.getReceivingLocationId(),
                    batch.getId(),
                    SupplyChainMovementType.RECEIPT,
                    line.getAcceptedQuantity(),
                    unitCost,
                    "GRN",
                    grn.getId(),
                    "GRN-POST-" + grn.getId() + "-" + line.getItemId() + "-" + batchNum,
                    actorUserId,
                    actorRole,
                    "PO_GOODS_RECEIPT");

            acceptedValueLkr = acceptedValueLkr.add(unitCost.multiply(line.getAcceptedQuantity()));

            po.getItems().stream()
                    .filter(poLine -> poLine.getItemId().equals(line.getItemId()))
                    .findFirst()
                    .ifPresent(poLine -> {
                        BigDecimal prev = poLine.getReceivedQuantity() != null ? poLine.getReceivedQuantity() : BigDecimal.ZERO;
                        poLine.setReceivedQuantity(prev.add(line.getAcceptedQuantity()));
                    });
        }

        boolean allReceived = po.getItems().stream()
                .allMatch(l -> l.getReceivedQuantity() != null && l.getReceivedQuantity().compareTo(l.getOrderedQuantity()) >= 0);
        po.setStatus(allReceived ? PurchaseOrderStatus.RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);
        po.setUpdatedAt(Instant.now());
        poRepository.save(po);

        grn.setSupplierInvoiceRef(supplierInvoiceRef);
        grn.setInvoiceTotalLkr(invoiceTotalLkr);
        if (invoiceTotalLkr != null && invoiceTotalLkr.compareTo(acceptedValueLkr) != 0) {
            grn.setInvoiceDiscrepancyNotes("Invoice LKR " + invoiceTotalLkr + " differs from accepted value LKR " + acceptedValueLkr);
        }
        grn.setPostedToStock(true);
        grn.setPostedAt(Instant.now());
        return grnRepository.save(grn);
    }
}

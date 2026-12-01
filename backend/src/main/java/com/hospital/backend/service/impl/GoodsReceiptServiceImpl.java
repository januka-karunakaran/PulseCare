package com.hospital.backend.service.impl;

import com.hospital.backend.dto.procurement.GoodsReceiptItemRequest;
import com.hospital.backend.dto.procurement.GoodsReceiptResponseDTO;
import com.hospital.backend.dto.procurement.ReceiveGoodsRequest;
import com.hospital.backend.enums.*;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.*;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.GoodsReceiptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoodsReceiptServiceImpl implements GoodsReceiptService {

    private final GoodsReceiptNoteRepository grnRepository;
    private final PurchaseOrderRepository poRepository;
    private final PharmacyMedicineRepository medicineRepository;
    private final PharmacyStockBatchRepository stockBatchRepository;
    private final PharmacyStockMovementRepository stockMovementRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;
    private final MongoTransactionManager transactionManager;

    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    @Override
    public GoodsReceiptResponseDTO receiveGoods(ReceiveGoodsRequest request) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to process goods receipt");
        }

        if (transactionManager == null) {
            throw new IllegalStateException("FAIL-CLOSED: MongoTransactionManager is required for transactional goods receipt");
        }

        // Idempotency check before opening transaction
        String idempotencyKey = request.getIdempotencyKey().trim();
        Optional<GoodsReceiptNote> existing = grnRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Idempotent GRN replay detected for key {}", idempotencyKey);
            return mapToDTO(existing.get());
        }

        TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
        txTemplate.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);

        return txTemplate.execute(status -> {
            // Secondary idempotency guard inside transaction
            Optional<GoodsReceiptNote> insideTxExisting = grnRepository.findByIdempotencyKey(idempotencyKey);
            if (insideTxExisting.isPresent()) {
                return mapToDTO(insideTxExisting.get());
            }

            PurchaseOrder po = poRepository.findById(request.getPurchaseOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found with id: " + request.getPurchaseOrderId()));

            if (po.getStatus() != PurchaseOrderStatus.APPROVED && po.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
                throw new BadRequestException("Cannot receive goods for purchase order in status " + po.getStatus() + ". Only APPROVED or PARTIALLY_RECEIVED orders are eligible.");
            }

            User user = authz.getCurrentUser();
            String grnNumber = generateGrnNumber();
            Instant now = Instant.now();

            List<GoodsReceiptItem> receiptItems = new ArrayList<>();
            double totalReceived = 0.0;
            double totalAccepted = 0.0;
            BigDecimal totalCost = BigDecimal.ZERO;

            for (GoodsReceiptItemRequest itemReq : request.getItems()) {
                PurchaseOrderItem poItem = po.getItems().stream()
                        .filter(i -> i.getLineItemId().equals(itemReq.getLineItemId()) || i.getMedicineId().equals(itemReq.getMedicineId()))
                        .findFirst()
                        .orElseThrow(() -> new BadRequestException("Line item with ID " + itemReq.getLineItemId() + " does not belong to PO " + po.getPoNumber()));

                double receivedQty = itemReq.getReceivedQuantity();
                double acceptedQty = itemReq.getAcceptedQuantity() != null ? itemReq.getAcceptedQuantity() : receivedQty;
                double rejectedQty = itemReq.getRejectedQuantity() != null ? itemReq.getRejectedQuantity() : (receivedQty - acceptedQty);

                if (acceptedQty < 0 || rejectedQty < 0) {
                    throw new BadRequestException("Received quantities cannot be negative");
                }

                // Over-receipt prevention invariant
                if (acceptedQty > poItem.getRemainingQuantity()) {
                    throw new BadRequestException(String.format("Over-receipt violation on medicine %s: accepted quantity %.2f exceeds remaining approved quantity %.2f",
                            poItem.getMedicineName(), acceptedQty, poItem.getRemainingQuantity()));
                }

                // Expiry safety check
                boolean isExpired = itemReq.getExpiryDate().isBefore(now);
                InspectionOutcome outcome = isExpired ? InspectionOutcome.FAILED :
                        (itemReq.getInspectionOutcome() != null ? itemReq.getInspectionOutcome() : InspectionOutcome.PASSED);

                String rejectionReason = isExpired ? "Expired batch detected during goods receipt" : itemReq.getRejectionReason();
                if (outcome == InspectionOutcome.FAILED) {
                    rejectedQty = receivedQty;
                    acceptedQty = 0.0;
                }

                BigDecimal unitCost = poItem.getAgreedUnitCost().setScale(2, ROUNDING);
                BigDecimal lineCost = unitCost.multiply(BigDecimal.valueOf(acceptedQty)).setScale(2, ROUNDING);

                // 1. Create and persist PharmacyStockBatch
                BatchStatus batchStatus = outcome == InspectionOutcome.PASSED ? BatchStatus.AVAILABLE : BatchStatus.QUARANTINED;
                PharmacyStockBatch batch = PharmacyStockBatch.builder()
                        .medicineId(poItem.getMedicineId())
                        .batchNumber(itemReq.getBatchNumber().trim().toUpperCase())
                        .supplierReference(po.getSupplierCode())
                        .receivedAt(now)
                        .manufacturedAt(itemReq.getManufactureDate())
                        .expiryDate(itemReq.getExpiryDate())
                        .quantityReceived(acceptedQty > 0 ? acceptedQty : receivedQty)
                        .quantityAvailable(outcome == InspectionOutcome.PASSED ? acceptedQty : 0.0)
                        .quantityReserved(0.0)
                        .stockUnit(poItem.getUnit())
                        .storageLocation(itemReq.getStorageLocation() != null ? itemReq.getStorageLocation().trim() : "CENTRAL_STORES")
                        .unitCost(unitCost)
                        .purchaseOrderId(po.getId())
                        .status(batchStatus)
                        .createdAt(now)
                        .updatedAt(now)
                        .build();

                PharmacyStockBatch savedBatch = stockBatchRepository.save(batch);

                // 2. Append immutable stock movement ledger
                StockMovementType movType = outcome == InspectionOutcome.PASSED ? StockMovementType.STOCK_RECEIVED : StockMovementType.STOCK_QUARANTINED;
                PharmacyStockMovement movement = PharmacyStockMovement.builder()
                        .medicineId(poItem.getMedicineId())
                        .batchId(savedBatch.getId())
                        .movementType(movType)
                        .quantity(acceptedQty > 0 ? acceptedQty : receivedQty)
                        .unit(poItem.getUnit())
                        .unitCost(unitCost)
                        .totalCost(lineCost)
                        .referenceType("GRN")
                        .referenceId(grnNumber)
                        .idempotencyKey(idempotencyKey + ":" + itemReq.getLineItemId())
                        .actorUserId(user != null ? user.getId() : "SYSTEM")
                        .actorRole(user != null && user.getRole() != null ? user.getRole().name() : "PHARMACIST")
                        .occurredAt(now)
                        .reasonCode(outcome == InspectionOutcome.PASSED ? "GOODS_RECEIPT_ACCEPTED" : "GOODS_RECEIPT_QUARANTINED")
                        .build();
                stockMovementRepository.save(movement);

                // 3. Update PO line item progress
                poItem.setReceivedQuantity(poItem.getReceivedQuantity() + acceptedQty);
                poItem.setRemainingQuantity(Math.max(0.0, poItem.getRemainingQuantity() - acceptedQty));

                totalReceived += receivedQty;
                totalAccepted += acceptedQty;
                totalCost = totalCost.add(lineCost);

                receiptItems.add(GoodsReceiptItem.builder()
                        .lineItemId(poItem.getLineItemId())
                        .medicineId(poItem.getMedicineId())
                        .medicineCode(poItem.getMedicineCode())
                        .medicineName(poItem.getMedicineName())
                        .unit(poItem.getUnit())
                        .orderedQuantity(poItem.getOrderedQuantity())
                        .receivedQuantity(receivedQty)
                        .acceptedQuantity(acceptedQty)
                        .rejectedQuantity(rejectedQty)
                        .unitCost(unitCost)
                        .totalCost(lineCost)
                        .batchNumber(savedBatch.getBatchNumber())
                        .manufactureDate(savedBatch.getManufacturedAt())
                        .expiryDate(savedBatch.getExpiryDate())
                        .inspectionOutcome(outcome)
                        .rejectionReason(rejectionReason)
                        .batchId(savedBatch.getId())
                        .build());
            }

            // 4. Update overall PO status
            boolean allFullyReceived = po.getItems().stream().allMatch(i -> i.getRemainingQuantity() <= 0.0);
            po.setStatus(allFullyReceived ? PurchaseOrderStatus.RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);
            po.setUpdatedAt(now);
            poRepository.save(po);

            // 5. Save GoodsReceiptNote
            GoodsReceiptNote grn = GoodsReceiptNote.builder()
                    .grnNumber(grnNumber)
                    .purchaseOrderId(po.getId())
                    .poNumber(po.getPoNumber())
                    .supplierId(po.getSupplierId())
                    .supplierName(po.getSupplierName())
                    .deliveryNoteNumber(request.getDeliveryNoteNumber() != null ? request.getDeliveryNoteNumber().trim() : null)
                    .invoiceReference(request.getInvoiceReference() != null ? request.getInvoiceReference().trim() : null)
                    .status(GoodsReceiptStatus.RECEIVED)
                    .items(receiptItems)
                    .totalReceivedQuantity(totalReceived)
                    .totalAcceptedQuantity(totalAccepted)
                    .totalCost(totalCost)
                    .receivedAt(now)
                    .receivedByUserId(user != null ? user.getId() : "SYSTEM")
                    .receivedByUserName(user != null ? user.getFullName() : "System User")
                    .idempotencyKey(idempotencyKey)
                    .notes(request.getNotes() != null ? request.getNotes().trim() : null)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            GoodsReceiptNote savedGrn = grnRepository.save(grn);

            auditService.audit(null, "GoodsReceiptNote", savedGrn.getId(),
                    ClinicalAuditAction.GOODS_RECEIVED, "SUCCESS", null,
                    String.format("Goods Receipt %s processed for PO %s. Accepted Qty: %.2f, Cost: %s",
                            savedGrn.getGrnNumber(), po.getPoNumber(), totalAccepted, totalCost));

            log.info("Processed GRN {} for PO {}, accepted {} items", savedGrn.getGrnNumber(), po.getPoNumber(), receiptItems.size());
            return mapToDTO(savedGrn);
        });
    }

    @Override
    public GoodsReceiptResponseDTO getGoodsReceiptById(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view goods receipts");
        }
        GoodsReceiptNote grn = grnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goods receipt not found with id: " + id));
        return mapToDTO(grn);
    }

    @Override
    public GoodsReceiptResponseDTO getGoodsReceiptByNumber(String grnNumber) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view goods receipts");
        }
        GoodsReceiptNote grn = grnRepository.findByGrnNumber(grnNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Goods receipt not found with number: " + grnNumber));
        return mapToDTO(grn);
    }

    @Override
    public Page<GoodsReceiptResponseDTO> listGoodsReceipts(String purchaseOrderId, Pageable pageable) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view goods receipts");
        }
        if (purchaseOrderId != null && !purchaseOrderId.isBlank()) {
            return grnRepository.findByPurchaseOrderId(purchaseOrderId, pageable).map(this::mapToDTO);
        } else {
            return grnRepository.findAll(pageable).map(this::mapToDTO);
        }
    }

    private synchronized String generateGrnNumber() {
        int year = Year.now().getValue();
        long count = grnRepository.count() + 1;
        return String.format("GRN-%d-%05d", year, count);
    }

    private GoodsReceiptResponseDTO mapToDTO(GoodsReceiptNote grn) {
        List<GoodsReceiptResponseDTO.GoodsReceiptItemDTO> itemDTOs = grn.getItems().stream()
                .map(i -> GoodsReceiptResponseDTO.GoodsReceiptItemDTO.builder()
                        .lineItemId(i.getLineItemId())
                        .medicineId(i.getMedicineId())
                        .medicineCode(i.getMedicineCode())
                        .medicineName(i.getMedicineName())
                        .unit(i.getUnit())
                        .orderedQuantity(i.getOrderedQuantity())
                        .receivedQuantity(i.getReceivedQuantity())
                        .acceptedQuantity(i.getAcceptedQuantity())
                        .rejectedQuantity(i.getRejectedQuantity())
                        .unitCost(i.getUnitCost())
                        .totalCost(i.getTotalCost())
                        .batchNumber(i.getBatchNumber())
                        .manufactureDate(i.getManufactureDate())
                        .expiryDate(i.getExpiryDate())
                        .inspectionOutcome(i.getInspectionOutcome())
                        .rejectionReason(i.getRejectionReason())
                        .batchId(i.getBatchId())
                        .build()).collect(Collectors.toList());

        return GoodsReceiptResponseDTO.builder()
                .id(grn.getId())
                .grnNumber(grn.getGrnNumber())
                .purchaseOrderId(grn.getPurchaseOrderId())
                .poNumber(grn.getPoNumber())
                .supplierId(grn.getSupplierId())
                .supplierName(grn.getSupplierName())
                .deliveryNoteNumber(grn.getDeliveryNoteNumber())
                .invoiceReference(grn.getInvoiceReference())
                .status(grn.getStatus())
                .items(itemDTOs)
                .totalReceivedQuantity(grn.getTotalReceivedQuantity())
                .totalAcceptedQuantity(grn.getTotalAcceptedQuantity())
                .totalCost(grn.getTotalCost())
                .receivedAt(grn.getReceivedAt())
                .receivedByUserId(grn.getReceivedByUserId())
                .receivedByUserName(grn.getReceivedByUserName())
                .idempotencyKey(grn.getIdempotencyKey())
                .notes(grn.getNotes())
                .createdAt(grn.getCreatedAt())
                .version(grn.getVersion())
                .build();
    }
}

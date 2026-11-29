package com.hospital.backend.service.impl;

import com.hospital.backend.dto.procurement.CreateSupplierReturnRequest;
import com.hospital.backend.dto.procurement.SupplierReturnResponseDTO;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.StockMovementType;
import com.hospital.backend.enums.SupplierReturnStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.*;
import com.hospital.backend.repository.*;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.SupplierReturnService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupplierReturnServiceImpl implements SupplierReturnService {

    private final SupplierReturnRepository returnRepository;
    private final SupplierRepository supplierRepository;
    private final PharmacyMedicineRepository medicineRepository;
    private final PharmacyStockBatchRepository stockBatchRepository;
    private final PharmacyStockMovementRepository stockMovementRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    @Override
    public SupplierReturnResponseDTO createSupplierReturn(CreateSupplierReturnRequest request) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to initiate supplier returns");
        }

        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + request.getSupplierId()));

        User user = authz.getCurrentUser();
        List<SupplierReturnItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CreateSupplierReturnRequest.SupplierReturnItemRequest itemReq : request.getItems()) {
            PharmacyStockBatch batch = stockBatchRepository.findById(itemReq.getBatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found with id: " + itemReq.getBatchId()));

            PharmacyMedicine med = medicineRepository.findById(batch.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + batch.getMedicineId()));

            double returnQty = itemReq.getReturnQuantity();
            double availableOrQuarantined = batch.getQuantityAvailable() != null ? batch.getQuantityAvailable() : 0.0;
            if (returnQty > availableOrQuarantined && returnQty > batch.getQuantityReceived()) {
                throw new BadRequestException("Return quantity " + returnQty + " exceeds batch quantity for lot " + batch.getBatchNumber());
            }

            BigDecimal unitCost = batch.getUnitCost() != null ? batch.getUnitCost() : BigDecimal.ZERO;
            BigDecimal lineTotal = unitCost.multiply(BigDecimal.valueOf(returnQty)).setScale(2, ROUNDING);

            items.add(SupplierReturnItem.builder()
                    .medicineId(med.getId())
                    .medicineCode(med.getMedicineCode())
                    .medicineName(med.getGenericName())
                    .batchId(batch.getId())
                    .batchNumber(batch.getBatchNumber())
                    .returnQuantity(returnQty)
                    .unitCost(unitCost)
                    .totalAmount(lineTotal)
                    .reason(itemReq.getReason() != null ? itemReq.getReason().trim() : request.getReturnReason())
                    .build());

            totalAmount = totalAmount.add(lineTotal);
        }

        Instant now = Instant.now();
        SupplierReturn ret = SupplierReturn.builder()
                .returnNumber(generateReturnNumber())
                .supplierId(supplier.getId())
                .supplierName(supplier.getName())
                .purchaseOrderId(request.getPurchaseOrderId())
                .grnId(request.getGrnId())
                .status(SupplierReturnStatus.DRAFT)
                .items(items)
                .totalAmount(totalAmount.setScale(2, ROUNDING))
                .creditNoteReference(request.getCreditNoteReference())
                .returnReason(request.getReturnReason().trim())
                .returnedByUserId(user != null ? user.getId() : "SYSTEM")
                .createdAt(now)
                .updatedAt(now)
                .build();

        SupplierReturn saved = returnRepository.save(ret);
        log.info("Created draft supplier return {} for supplier {}", saved.getReturnNumber(), saved.getSupplierName());
        return mapToDTO(saved);
    }

    @Override
    @Transactional
    public SupplierReturnResponseDTO dispatchSupplierReturn(String id) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Only Administrators can dispatch supplier returns");
        }

        SupplierReturn ret = returnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier return not found with id: " + id));

        if (ret.getStatus() != SupplierReturnStatus.DRAFT && ret.getStatus() != SupplierReturnStatus.SUBMITTED) {
            throw new BadRequestException("Cannot dispatch return in status: " + ret.getStatus());
        }

        User user = authz.getCurrentUser();
        Instant now = Instant.now();

        // Reduce inventory and write stock movements
        for (SupplierReturnItem item : ret.getItems()) {
            PharmacyStockBatch batch = stockBatchRepository.findById(item.getBatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found with id: " + item.getBatchId()));

            double returnQty = item.getReturnQuantity();
            if (batch.getQuantityAvailable() != null && batch.getQuantityAvailable() >= returnQty) {
                batch.setQuantityAvailable(batch.getQuantityAvailable() - returnQty);
            }
            stockBatchRepository.save(batch);

            PharmacyStockMovement movement = PharmacyStockMovement.builder()
                    .medicineId(item.getMedicineId())
                    .batchId(batch.getId())
                    .movementType(StockMovementType.STOCK_WRITTEN_OFF)
                    .quantity(returnQty)
                    .unitCost(item.getUnitCost())
                    .totalCost(item.getTotalAmount())
                    .referenceType("SUPPLIER_RETURN")
                    .referenceId(ret.getReturnNumber())
                    .actorUserId(user != null ? user.getId() : "SYSTEM")
                    .actorRole("ADMIN")
                    .occurredAt(now)
                    .reasonCode("SUPPLIER_RETURN_DISPATCHED")
                    .build();
            stockMovementRepository.save(movement);
        }

        ret.setStatus(SupplierReturnStatus.DISPATCHED);
        ret.setDispatchedAt(now);
        ret.setUpdatedAt(now);
        SupplierReturn saved = returnRepository.save(ret);

        auditService.audit(null, "SupplierReturn", saved.getId(),
                ClinicalAuditAction.SUPPLIER_RETURN_PROCESSED, "SUCCESS", null,
                "Dispatched supplier return " + saved.getReturnNumber() + ", total: " + saved.getTotalAmount());
        return mapToDTO(saved);
    }

    @Override
    public SupplierReturnResponseDTO completeSupplierReturn(String id, String creditNoteReference) {
        if (!authz.canApproveProcurement()) {
            throw new AccessDeniedException("Only Administrators can complete supplier returns");
        }

        SupplierReturn ret = returnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier return not found with id: " + id));

        if (ret.getStatus() != SupplierReturnStatus.DISPATCHED) {
            throw new BadRequestException("Only DISPATCHED returns can be marked completed. Current: " + ret.getStatus());
        }

        ret.setStatus(SupplierReturnStatus.COMPLETED);
        if (creditNoteReference != null && !creditNoteReference.isBlank()) {
            ret.setCreditNoteReference(creditNoteReference.trim());
        }
        ret.setCompletedAt(Instant.now());
        ret.setUpdatedAt(Instant.now());

        SupplierReturn saved = returnRepository.save(ret);
        return mapToDTO(saved);
    }

    @Override
    public SupplierReturnResponseDTO getSupplierReturnById(String id) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view supplier returns");
        }
        SupplierReturn ret = returnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier return not found with id: " + id));
        return mapToDTO(ret);
    }

    @Override
    public Page<SupplierReturnResponseDTO> listSupplierReturns(String supplierId, Pageable pageable) {
        if (!authz.canManageProcurement()) {
            throw new AccessDeniedException("Not authorized to view supplier returns");
        }
        if (supplierId != null && !supplierId.isBlank()) {
            return returnRepository.findBySupplierId(supplierId, pageable).map(this::mapToDTO);
        } else {
            return returnRepository.findAll(pageable).map(this::mapToDTO);
        }
    }

    private synchronized String generateReturnNumber() {
        int year = Year.now().getValue();
        long count = returnRepository.count() + 1;
        return String.format("RET-%d-%05d", year, count);
    }

    private SupplierReturnResponseDTO mapToDTO(SupplierReturn ret) {
        List<SupplierReturnResponseDTO.SupplierReturnItemDTO> itemDTOs = ret.getItems().stream()
                .map(i -> SupplierReturnResponseDTO.SupplierReturnItemDTO.builder()
                        .medicineId(i.getMedicineId())
                        .medicineCode(i.getMedicineCode())
                        .medicineName(i.getMedicineName())
                        .batchId(i.getBatchId())
                        .batchNumber(i.getBatchNumber())
                        .returnQuantity(i.getReturnQuantity())
                        .unitCost(i.getUnitCost())
                        .totalAmount(i.getTotalAmount())
                        .reason(i.getReason())
                        .build()).collect(Collectors.toList());

        return SupplierReturnResponseDTO.builder()
                .id(ret.getId())
                .returnNumber(ret.getReturnNumber())
                .supplierId(ret.getSupplierId())
                .supplierName(ret.getSupplierName())
                .purchaseOrderId(ret.getPurchaseOrderId())
                .grnId(ret.getGrnId())
                .status(ret.getStatus())
                .items(itemDTOs)
                .totalAmount(ret.getTotalAmount())
                .creditNoteReference(ret.getCreditNoteReference())
                .returnReason(ret.getReturnReason())
                .returnedByUserId(ret.getReturnedByUserId())
                .returnedAt(ret.getReturnedAt())
                .dispatchedAt(ret.getDispatchedAt())
                .completedAt(ret.getCompletedAt())
                .createdAt(ret.getCreatedAt())
                .build();
    }
}

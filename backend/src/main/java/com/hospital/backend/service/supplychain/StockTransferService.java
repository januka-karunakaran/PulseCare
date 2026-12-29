package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.StockTransferStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockTransfer;
import com.hospital.backend.repository.supplychain.StockTransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockTransferService {

    private final StockTransferRepository transferRepository;
    private final StockLedgerService ledgerService;
    private final SupplyChainBatchService batchService;

    public StockTransfer requestTransfer(String facilityId, StockTransfer req, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        if (req.getSourceLocationId() == null || req.getDestinationLocationId() == null) {
            throw new IllegalArgumentException("Source and destination locations are required");
        }
        if (req.getSourceLocationId().equals(req.getDestinationLocationId())) {
            throw new IllegalArgumentException("Source and destination locations must differ");
        }
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("At least one transfer item is required");
        }
        return transferRepository.save(StockTransfer.builder()
                .facilityId(tenant)
                .transferNumber("TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .sourceLocationId(req.getSourceLocationId())
                .destinationLocationId(req.getDestinationLocationId())
                .items(req.getItems())
                .status(StockTransferStatus.REQUESTED)
                .requestedByUserId(actorUserId)
                .createdAt(Instant.now())
                .build());
    }

    public StockTransfer approveTransfer(String facilityId, String id, String actorUserId) {
        StockTransfer trf = getById(facilityId, id);
        if (trf.getStatus() != StockTransferStatus.REQUESTED) {
            throw new IllegalStateException("Only REQUESTED transfers can be approved");
        }
        if (actorUserId != null && actorUserId.equalsIgnoreCase(trf.getRequestedByUserId())) {
            throw new SecurityException("Segregation of duties: requester cannot approve own transfer");
        }
        trf.setStatus(StockTransferStatus.APPROVED);
        trf.setApprovedByUserId(actorUserId);
        return transferRepository.save(trf);
    }

    public StockTransfer dispatchTransfer(String facilityId, String id, String actorUserId, String actorRole) {
        String tenant = normalizeFacility(facilityId);
        StockTransfer trf = getById(tenant, id);
        if (trf.getStatus() != StockTransferStatus.APPROVED) {
            throw new IllegalStateException("Transfer must be APPROVED before dispatch");
        }
        for (StockTransfer.TransferLine line : trf.getItems()) {
            BigDecimal qty = line.getDispatchedQuantity() != null ? line.getDispatchedQuantity() : line.getRequestedQuantity();
            line.setDispatchedQuantity(qty);
            if (line.getBatchId() != null && !line.getBatchId().isBlank()) {
                batchService.consumeFromBatch(tenant, line.getBatchId(), qty);
            }
            ledgerService.recordMovement(
                    tenant, line.getItemId(), line.getSku(), trf.getSourceLocationId(), line.getBatchId(),
                    SupplyChainMovementType.TRANSFER_OUT, qty, BigDecimal.ZERO,
                    "TRANSFER", trf.getId(), "TRF-OUT-" + trf.getId() + "-" + line.getItemId(),
                    actorUserId, actorRole, "INTER_LOCATION_TRANSFER_DISPATCH");
        }
        trf.setStatus(StockTransferStatus.IN_TRANSIT);
        trf.setDispatchedAt(Instant.now());
        return transferRepository.save(trf);
    }

    public StockTransfer confirmReceipt(String facilityId, String id, List<StockTransfer.TransferLine> receivedLines, String actorUserId, String actorRole) {
        String tenant = normalizeFacility(facilityId);
        StockTransfer trf = getById(tenant, id);
        if (trf.getStatus() != StockTransferStatus.IN_TRANSIT) {
            throw new IllegalStateException("Transfer must be IN_TRANSIT to confirm receipt");
        }
        boolean discrepancy = false;
        for (int i = 0; i < trf.getItems().size(); i++) {
            StockTransfer.TransferLine orig = trf.getItems().get(i);
            BigDecimal recQty = (receivedLines != null && i < receivedLines.size() && receivedLines.get(i).getReceivedQuantity() != null)
                    ? receivedLines.get(i).getReceivedQuantity()
                    : orig.getDispatchedQuantity();
            orig.setReceivedQuantity(recQty);
            if (receivedLines != null && i < receivedLines.size()) {
                orig.setDiscrepancyNotes(receivedLines.get(i).getDiscrepancyNotes());
            }
            if (recQty.compareTo(orig.getDispatchedQuantity()) != 0) {
                discrepancy = true;
            }
            if (recQty.compareTo(BigDecimal.ZERO) > 0) {
                ledgerService.recordMovement(
                        tenant, orig.getItemId(), orig.getSku(), trf.getDestinationLocationId(), orig.getBatchId(),
                        SupplyChainMovementType.TRANSFER_IN, recQty, BigDecimal.ZERO,
                        "TRANSFER", trf.getId(), "TRF-IN-" + trf.getId() + "-" + orig.getItemId(),
                        actorUserId, actorRole, "INTER_LOCATION_TRANSFER_RECEIPT");
            }
        }
        trf.setStatus(discrepancy ? StockTransferStatus.DISCREPANCY_LOGGED : StockTransferStatus.RECEIVED);
        trf.setReceivedByUserId(actorUserId);
        trf.setReceivedAt(Instant.now());
        return transferRepository.save(trf);
    }

    public StockTransfer getById(String facilityId, String id) {
        String tenant = normalizeFacility(facilityId);
        StockTransfer trf = transferRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock transfer not found: " + id));
        if (!tenant.equals(trf.getFacilityId())) {
            throw new IllegalStateException("Cross-facility transfer access denied");
        }
        return trf;
    }

    public List<StockTransfer> list(String facilityId) {
        return transferRepository.findByFacilityIdOrderByCreatedAtDesc(normalizeFacility(facilityId));
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.model.supplychain.StockCountSession;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import com.hospital.backend.repository.supplychain.StockCountSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockCountService {

    private final StockCountSessionRepository countRepository;
    private final StockBalanceRepository balanceRepository;
    private final StockLedgerService ledgerService;

    public StockCountSession startSession(String facilityId, String locationId, boolean blindCount, List<String> itemIds, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        List<StockBalance> balances = balanceRepository.findByFacilityIdAndLocationId(tenant, locationId);
        List<StockCountSession.CountLine> lines = balances.stream()
                .filter(b -> itemIds == null || itemIds.isEmpty() || itemIds.contains(b.getItemId()))
                .map(b -> StockCountSession.CountLine.builder()
                        .itemId(b.getItemId())
                        .sku(b.getSku())
                        .expectedQuantity(b.getOnHandQuantity())
                        .build())
                .toList();

        return countRepository.save(StockCountSession.builder()
                .facilityId(tenant)
                .countNumber("CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .locationId(locationId)
                .blindCount(blindCount)
                .status("OPEN")
                .lines(lines)
                .createdByUserId(actorUserId)
                .createdAt(Instant.now())
                .build());
    }

    public StockCountSession getForCounter(String facilityId, String id) {
        StockCountSession session = getById(facilityId, id);
        if (session.isBlindCount() && !"RECONCILED".equals(session.getStatus())) {
            List<StockCountSession.CountLine> masked = session.getLines().stream()
                    .map(l -> StockCountSession.CountLine.builder()
                            .itemId(l.getItemId())
                            .sku(l.getSku())
                            .expectedQuantity(null)
                            .physicalCountQuantity(l.getPhysicalCountQuantity())
                            .varianceQuantity(null)
                            .build())
                    .toList();
            return StockCountSession.builder()
                    .id(session.getId()).facilityId(session.getFacilityId()).countNumber(session.getCountNumber())
                    .locationId(session.getLocationId()).blindCount(true).status(session.getStatus())
                    .lines(masked).createdByUserId(session.getCreatedByUserId()).createdAt(session.getCreatedAt())
                    .build();
        }
        return session;
    }

    public StockCountSession submitCounts(String facilityId, String id, Map<String, BigDecimal> physicalCounts) {
        StockCountSession session = getById(facilityId, id);
        if (!"OPEN".equals(session.getStatus())) {
            throw new IllegalStateException("Count session must be OPEN to submit counts");
        }
        for (StockCountSession.CountLine line : session.getLines()) {
            BigDecimal counted = physicalCounts.get(line.getItemId());
            if (counted == null || counted.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Valid non-negative physical count required for item " + line.getItemId());
            }
            line.setPhysicalCountQuantity(counted);
            line.setVarianceQuantity(counted.subtract(line.getExpectedQuantity()));
        }
        session.setStatus("COUNTED");
        return countRepository.save(session);
    }

    public StockCountSession reconcileSession(String facilityId, String id, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        StockCountSession session = getById(tenant, id);
        if (!"COUNTED".equals(session.getStatus())) {
            throw new IllegalStateException("Count session must be COUNTED before reconciliation");
        }
        if (actorUserId != null && actorUserId.equalsIgnoreCase(session.getCreatedByUserId())) {
            throw new SecurityException("Segregation of duties: session creator cannot reconcile own count");
        }
        for (StockCountSession.CountLine line : session.getLines()) {
            BigDecimal variance = line.getVarianceQuantity();
            if (variance != null && variance.compareTo(BigDecimal.ZERO) != 0) {
                SupplyChainMovementType type = variance.compareTo(BigDecimal.ZERO) > 0
                        ? SupplyChainMovementType.ADJUSTMENT_IN
                        : SupplyChainMovementType.ADJUSTMENT_OUT;
                ledgerService.recordMovement(
                        tenant, line.getItemId(), line.getSku(), session.getLocationId(), null,
                        type, variance.abs(), BigDecimal.ZERO,
                        "STOCK_COUNT", session.getId(), "CNT-REC-" + session.getId() + "-" + line.getItemId(),
                        actorUserId, "ADMIN", "CYCLE_COUNT_RECONCILIATION");
            }
        }
        session.setStatus("RECONCILED");
        session.setApprovedByUserId(actorUserId);
        session.setReconciledAt(Instant.now());
        return countRepository.save(session);
    }

    public StockCountSession getById(String facilityId, String id) {
        String tenant = normalizeFacility(facilityId);
        StockCountSession session = countRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stock count session not found: " + id));
        if (!tenant.equals(session.getFacilityId())) {
            throw new IllegalStateException("Cross-facility stock count access denied");
        }
        return session;
    }

    public List<StockCountSession> list(String facilityId) {
        return countRepository.findByFacilityIdOrderByCreatedAtDesc(normalizeFacility(facilityId));
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.ReservationStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockReservation;
import com.hospital.backend.repository.supplychain.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockReservationService {

    private final StockReservationRepository reservationRepository;
    private final StockLedgerService ledgerService;

    public StockReservation reserveStock(
            String facilityId,
            String itemId,
            String sku,
            String locationId,
            String batchId,
            BigDecimal quantity,
            String referenceType,
            String referenceId,
            String idempotencyKey,
            String actorUserId,
            String actorRole,
            Integer ttlMinutes) {
        String tenant = normalizeFacility(facilityId);
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Reservation quantity must be strictly positive");
        }
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = reservationRepository.findByFacilityIdAndIdempotencyKey(tenant, idempotencyKey.trim());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        ledgerService.recordMovement(
                tenant, itemId, sku, locationId, batchId,
                SupplyChainMovementType.RESERVATION, quantity, BigDecimal.ZERO,
                referenceType, referenceId,
                idempotencyKey != null ? "RES-" + idempotencyKey.trim() : null,
                actorUserId, actorRole, "STOCK_RESERVATION");

        Instant now = Instant.now();
        int minutes = ttlMinutes != null && ttlMinutes > 0 ? ttlMinutes : 60;
        return reservationRepository.save(StockReservation.builder()
                .facilityId(tenant)
                .itemId(itemId)
                .sku(sku)
                .locationId(locationId)
                .batchId(batchId)
                .quantity(quantity)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .idempotencyKey(idempotencyKey != null ? idempotencyKey.trim() : null)
                .status(ReservationStatus.ACTIVE)
                .expiresAt(now.plus(minutes, ChronoUnit.MINUTES))
                .createdByUserId(actorUserId)
                .createdAt(now)
                .build());
    }

    public StockReservation releaseReservation(String facilityId, String reservationId, String actorUserId, String actorRole, String reason) {
        String tenant = normalizeFacility(facilityId);
        StockReservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));
        if (!tenant.equals(res.getFacilityId())) {
            throw new IllegalStateException("Cross-facility reservation access denied");
        }
        if (res.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalStateException("Reservation is not active: " + res.getStatus());
        }

        ledgerService.recordMovement(
                tenant, res.getItemId(), res.getSku(), res.getLocationId(), res.getBatchId(),
                SupplyChainMovementType.RESERVATION_RELEASE, res.getQuantity(), BigDecimal.ZERO,
                res.getReferenceType(), res.getReferenceId(),
                "REL-" + res.getId(), actorUserId, actorRole, reason != null ? reason : "RESERVATION_RELEASE");

        res.setStatus(ReservationStatus.RELEASED);
        res.setReleasedAt(Instant.now());
        return reservationRepository.save(res);
    }

    public int expireStaleReservations(String facilityId, Instant asOf) {
        String tenant = normalizeFacility(facilityId);
        Instant cutoff = asOf != null ? asOf : Instant.now();
        List<StockReservation> stale = reservationRepository.findByFacilityIdAndStatusAndExpiresAtBefore(
                tenant, ReservationStatus.ACTIVE, cutoff);
        int expiredCount = 0;
        for (StockReservation res : stale) {
            ledgerService.recordMovement(
                    tenant, res.getItemId(), res.getSku(), res.getLocationId(), res.getBatchId(),
                    SupplyChainMovementType.RESERVATION_RELEASE, res.getQuantity(), BigDecimal.ZERO,
                    res.getReferenceType(), res.getReferenceId(),
                    "EXP-" + res.getId(), "SYSTEM", "SYSTEM", "RESERVATION_EXPIRED");
            res.setStatus(ReservationStatus.EXPIRED);
            res.setReleasedAt(cutoff);
            reservationRepository.save(res);
            expiredCount++;
        }
        return expiredCount;
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

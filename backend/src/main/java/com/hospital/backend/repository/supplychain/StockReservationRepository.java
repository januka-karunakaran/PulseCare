package com.hospital.backend.repository.supplychain;

import com.hospital.backend.enums.supplychain.ReservationStatus;
import com.hospital.backend.model.supplychain.StockReservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface StockReservationRepository extends MongoRepository<StockReservation, String> {
    Optional<StockReservation> findByFacilityIdAndIdempotencyKey(String facilityId, String idempotencyKey);
    List<StockReservation> findByFacilityIdAndStatusAndExpiresAtBefore(String facilityId, ReservationStatus status, Instant cutoff);
    List<StockReservation> findByFacilityIdAndLocationIdOrderByCreatedAtDesc(String facilityId, String locationId);
}

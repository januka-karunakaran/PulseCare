package com.hospital.backend.repository;

import com.hospital.backend.enums.OrBookingStatus;
import com.hospital.backend.model.OrScheduleBooking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OrScheduleBookingRepository extends MongoRepository<OrScheduleBooking, String> {
    Optional<OrScheduleBooking> findByIdempotencyKey(String idempotencyKey);
    List<OrScheduleBooking> findBySiteIdAndRoomIdAndStatusAndStartAtLessThanAndEffectiveEndAtGreaterThan(
            String siteId, String roomId, OrBookingStatus status, Instant effectiveEndAt, Instant startAt);
}

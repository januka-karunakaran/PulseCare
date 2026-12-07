package com.hospital.backend.repository;

import com.hospital.backend.model.ImagingScheduleBooking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ImagingScheduleBookingRepository extends MongoRepository<ImagingScheduleBooking, String> {
    Optional<ImagingScheduleBooking> findByIdempotencyKey(String idempotencyKey);
    List<ImagingScheduleBooking> findBySiteIdAndModalityIdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
            String siteId, String modalityId, String status, Instant endAt, Instant startAt);
}

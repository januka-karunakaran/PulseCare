package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingScheduleBooking;
import com.hospital.backend.repository.ImagingScheduleBookingRepository;
import com.hospital.backend.service.ImagingSchedulingService;
import com.hospital.backend.service.RadiologyModalityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImagingSchedulingServiceImpl implements ImagingSchedulingService {

    private final ImagingScheduleBookingRepository repository;
    private final RadiologyModalityService modalityService;

    @Override
    @Transactional
    public ImagingScheduleBooking bookSlot(String siteId, String modalityId, String orderId, Instant startAt, Instant endAt, String idempotencyKey, String actorId) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (!startAt.isBefore(endAt)) {
            throw new IllegalArgumentException("startAt must be before endAt");
        }
        if (!modalityService.isModalityAvailable(modalityId)) {
            throw new IllegalStateException("Modality is not available: " + modalityId);
        }
        List<ImagingScheduleBooking> conflicts = repository
                .findBySiteIdAndModalityIdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
                        siteId, modalityId, "CONFIRMED", endAt, startAt);
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Imaging slot conflicts with existing booking");
        }
        return repository.save(ImagingScheduleBooking.builder()
                .siteId(siteId)
                .modalityId(modalityId)
                .orderId(orderId)
                .startAt(startAt)
                .endAt(endAt)
                .status("CONFIRMED")
                .idempotencyKey(idempotencyKey)
                .updatedBy(actorId)
                .build());
    }
}

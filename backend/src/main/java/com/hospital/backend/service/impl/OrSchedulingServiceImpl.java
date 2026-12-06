package com.hospital.backend.service.impl;

import com.hospital.backend.dto.or.ScheduleOrRequest;
import com.hospital.backend.enums.OrBookingStatus;
import com.hospital.backend.model.OrScheduleBooking;
import com.hospital.backend.repository.OrScheduleBookingRepository;
import com.hospital.backend.service.OperatingRoomService;
import com.hospital.backend.service.OrSchedulingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrSchedulingServiceImpl implements OrSchedulingService {

    private final OrScheduleBookingRepository bookingRepository;
    private final OperatingRoomService operatingRoomService;

    @Override
    @Transactional
    public OrScheduleBooking bookRoom(ScheduleOrRequest request, String actorId) {
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            var existing = bookingRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        if (!request.getStartAt().isBefore(request.getEndAt())) {
            throw new IllegalArgumentException("startAt must be strictly before endAt");
        }
        if (!operatingRoomService.isRoomBookable(request.getRoomId())) {
            throw new IllegalStateException("Operating room is not available for booking: " + request.getRoomId());
        }

        Instant effectiveEnd = request.getEndAt().plus(request.getTurnoverMinutes(), ChronoUnit.MINUTES);
        List<OrScheduleBooking> conflicts = bookingRepository
                .findBySiteIdAndRoomIdAndStatusAndStartAtLessThanAndEffectiveEndAtGreaterThan(
                        request.getSiteId(), request.getRoomId(), OrBookingStatus.CONFIRMED,
                        effectiveEnd, request.getStartAt());
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Operating room time slot conflicts with existing booking or turnover buffer");
        }

        OrScheduleBooking booking = OrScheduleBooking.builder()
                .siteId(request.getSiteId())
                .roomId(request.getRoomId())
                .caseId(request.getCaseId())
                .idempotencyKey(request.getIdempotencyKey())
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .turnoverMinutes(request.getTurnoverMinutes())
                .effectiveEndAt(effectiveEnd)
                .status(OrBookingStatus.CONFIRMED)
                .updatedBy(actorId)
                .build();
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public OrScheduleBooking reschedule(String bookingId, ScheduleOrRequest newRequest, String actorId) {
        OrScheduleBooking oldBooking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));
        if (oldBooking.getStatus() != OrBookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED bookings can be rescheduled");
        }
        oldBooking.setStatus(OrBookingStatus.RESCHEDULED);
        oldBooking.setUpdatedBy(actorId);
        bookingRepository.save(oldBooking);

        OrScheduleBooking next = bookRoom(newRequest, actorId);
        next.setRescheduledFromBookingId(oldBooking.getId());
        return bookingRepository.save(next);
    }

    @Override
    @Transactional
    public OrScheduleBooking cancelBooking(String bookingId, String reason, String actorId) {
        OrScheduleBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));
        if (booking.getStatus() == OrBookingStatus.CANCELLED) {
            return booking;
        }
        booking.setStatus(OrBookingStatus.CANCELLED);
        booking.setCancellationReason(reason);
        booking.setUpdatedBy(actorId);
        return bookingRepository.save(booking);
    }
}

package com.hospital.backend.service;

import com.hospital.backend.model.ImagingScheduleBooking;

import java.time.Instant;

public interface ImagingSchedulingService {
    ImagingScheduleBooking bookSlot(String siteId, String modalityId, String orderId, Instant startAt, Instant endAt, String idempotencyKey, String actorId);
}

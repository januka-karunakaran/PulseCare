package com.hospital.backend.service;

import com.hospital.backend.dto.or.ScheduleOrRequest;
import com.hospital.backend.model.OrScheduleBooking;

public interface OrSchedulingService {
    OrScheduleBooking bookRoom(ScheduleOrRequest request, String actorId);
    OrScheduleBooking reschedule(String bookingId, ScheduleOrRequest newRequest, String actorId);
    OrScheduleBooking cancelBooking(String bookingId, String reason, String actorId);
}

package com.hospital.backend.service;

import com.hospital.backend.dto.or.ScheduleOrRequest;
import com.hospital.backend.enums.OrBookingStatus;
import com.hospital.backend.model.OrScheduleBooking;
import com.hospital.backend.repository.OrScheduleBookingRepository;
import com.hospital.backend.service.impl.OrSchedulingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrSchedulingServiceTest {

    @Mock
    private OrScheduleBookingRepository bookingRepository;
    @Mock
    private OperatingRoomService operatingRoomService;

    @InjectMocks
    private OrSchedulingServiceImpl orSchedulingService;

    @Test
    void bookRoom_rejectsOverlappingSlotOrTurnoverBuffer() {
        ScheduleOrRequest req = new ScheduleOrRequest();
        req.setSiteId("MAIN");
        req.setRoomId("OR-1");
        req.setCaseId("C-1");
        req.setStartAt(Instant.parse("2026-12-10T08:00:00Z"));
        req.setEndAt(Instant.parse("2026-12-10T10:00:00Z"));
        req.setTurnoverMinutes(30);

        when(operatingRoomService.isRoomBookable("OR-1")).thenReturn(true);
        when(bookingRepository.findBySiteIdAndRoomIdAndStatusAndStartAtLessThanAndEffectiveEndAtGreaterThan(
                any(), any(), any(), any(), any()))
                .thenReturn(List.of(OrScheduleBooking.builder().id("b-existing").build()));

        assertThrows(IllegalStateException.class, () -> orSchedulingService.bookRoom(req, "admin"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookRoom_supportsCrossMidnightBooking() {
        ScheduleOrRequest req = new ScheduleOrRequest();
        req.setSiteId("MAIN");
        req.setRoomId("OR-1");
        req.setCaseId("C-2");
        req.setStartAt(Instant.parse("2026-12-10T23:00:00Z"));
        req.setEndAt(Instant.parse("2026-12-11T01:30:00Z"));
        req.setTurnoverMinutes(15);

        when(operatingRoomService.isRoomBookable("OR-1")).thenReturn(true);
        when(bookingRepository.findBySiteIdAndRoomIdAndStatusAndStartAtLessThanAndEffectiveEndAtGreaterThan(
                any(), any(), any(), any(), any())).thenReturn(List.of());
        when(bookingRepository.save(any(OrScheduleBooking.class))).thenAnswer(inv -> inv.getArgument(0));

        OrScheduleBooking saved = orSchedulingService.bookRoom(req, "admin");
        assertEquals(OrBookingStatus.CONFIRMED, saved.getStatus());
        assertEquals(Instant.parse("2026-12-11T01:45:00Z"), saved.getEffectiveEndAt());
    }

    @Test
    void bookRoom_returnsExistingOnDuplicateIdempotencyKey() {
        OrScheduleBooking existing = OrScheduleBooking.builder().id("b1").status(OrBookingStatus.CONFIRMED).build();
        when(bookingRepository.findByIdempotencyKey("idem-sched-1")).thenReturn(Optional.of(existing));

        ScheduleOrRequest req = new ScheduleOrRequest();
        req.setIdempotencyKey("idem-sched-1");
        req.setSiteId("MAIN");
        req.setRoomId("OR-1");
        req.setCaseId("C-1");
        req.setStartAt(Instant.parse("2026-12-10T08:00:00Z"));
        req.setEndAt(Instant.parse("2026-12-10T10:00:00Z"));

        OrScheduleBooking result = orSchedulingService.bookRoom(req, "admin");
        assertEquals("b1", result.getId());
        verify(bookingRepository, never()).save(any());
    }
}

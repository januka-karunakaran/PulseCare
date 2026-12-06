package com.hospital.backend.integration;

import com.hospital.backend.dto.or.ScheduleOrRequest;
import com.hospital.backend.enums.OrBookingStatus;
import com.hospital.backend.model.OrScheduleBooking;
import com.hospital.backend.repository.OrScheduleBookingRepository;
import com.hospital.backend.service.OperatingRoomService;
import com.hospital.backend.service.impl.OrSchedulingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Phase04ResilienceIntegrationTest {

    @Mock
    private OrScheduleBookingRepository bookingRepository;
    @Mock
    private OperatingRoomService operatingRoomService;

    @InjectMocks
    private OrSchedulingServiceImpl schedulingService;

    @Test
    void concurrent20ThreadBooking_allowsAtMostOneConfirmedReservation() throws Exception {
        when(operatingRoomService.isRoomBookable("OR-1")).thenReturn(true);
        AtomicInteger confirmedCount = new AtomicInteger(0);
        when(bookingRepository.findBySiteIdAndRoomIdAndStatusAndStartAtLessThanAndEffectiveEndAtGreaterThan(
                any(), any(), any(), any(), any()))
                .thenAnswer(inv -> confirmedCount.get() > 0
                        ? List.of(OrScheduleBooking.builder().id("b-1").status(OrBookingStatus.CONFIRMED).build())
                        : List.of());
        when(bookingRepository.save(any(OrScheduleBooking.class))).thenAnswer(inv -> {
            if (confirmedCount.compareAndSet(0, 1)) {
                return inv.getArgument(0);
            }
            throw new IllegalStateException("Concurrent booking conflict");
        });

        ExecutorService pool = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger(0);
        for (int i = 0; i < 20; i++) {
            final int idx = i;
            pool.submit(() -> {
                try {
                    latch.await();
                    ScheduleOrRequest req = new ScheduleOrRequest();
                    req.setSiteId("MAIN");
                    req.setRoomId("OR-1");
                    req.setCaseId("C-" + idx);
                    req.setStartAt(Instant.parse("2026-12-15T08:00:00Z"));
                    req.setEndAt(Instant.parse("2026-12-15T10:00:00Z"));
                    schedulingService.bookRoom(req, "admin");
                    successes.incrementAndGet();
                } catch (Exception ignored) {
                }
            });
        }
        latch.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(1, successes.get());
    }
}

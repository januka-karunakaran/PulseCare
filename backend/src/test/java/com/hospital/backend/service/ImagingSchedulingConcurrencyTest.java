package com.hospital.backend.service;

import com.hospital.backend.model.ImagingScheduleBooking;
import com.hospital.backend.repository.ImagingScheduleBookingRepository;
import com.hospital.backend.service.impl.ImagingSchedulingServiceImpl;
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
class ImagingSchedulingConcurrencyTest {

    @Mock
    private ImagingScheduleBookingRepository repository;
    @Mock
    private RadiologyModalityService modalityService;

    @InjectMocks
    private ImagingSchedulingServiceImpl service;

    @Test
    void concurrent20ThreadBooking_allowsAtMostOneConfirmedSlot() throws Exception {
        when(modalityService.isModalityAvailable("MOD-1")).thenReturn(true);
        AtomicInteger confirmed = new AtomicInteger(0);
        when(repository.findBySiteIdAndModalityIdAndStatusAndStartAtLessThanAndEndAtGreaterThan(
                any(), any(), any(), any(), any()))
                .thenAnswer(inv -> confirmed.get() > 0
                        ? List.of(ImagingScheduleBooking.builder().id("b1").status("CONFIRMED").build())
                        : List.of());
        when(repository.save(any(ImagingScheduleBooking.class))).thenAnswer(inv -> {
            if (confirmed.compareAndSet(0, 1)) {
                return inv.getArgument(0);
            }
            throw new IllegalStateException("Concurrent slot conflict");
        });

        ExecutorService pool = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger(0);
        for (int i = 0; i < 20; i++) {
            final int idx = i;
            pool.submit(() -> {
                try {
                    latch.await();
                    service.bookSlot("MAIN", "MOD-1", "O-" + idx,
                            Instant.parse("2026-12-20T09:00:00Z"), Instant.parse("2026-12-20T09:30:00Z"),
                            "k-" + idx, "sched1");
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

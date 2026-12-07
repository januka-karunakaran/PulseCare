package com.hospital.backend.service;

import com.hospital.backend.model.IcuBedAllocation;
import com.hospital.backend.repository.IcuBedAllocationRepository;
import com.hospital.backend.service.impl.IcuOccupancyServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuOccupancyConcurrencyTest {

    @Mock
    private IcuBedAllocationRepository repository;
    @Mock
    private IcuBedService icuBedService;

    @InjectMocks
    private IcuOccupancyServiceImpl service;

    @Test
    void concurrent20ThreadIcuBedAllocation_allowsAtMostOneActiveAllocation() throws Exception {
        when(icuBedService.isBedAvailable("ICU-BED-1")).thenReturn(true);
        AtomicInteger active = new AtomicInteger(0);
        when(repository.existsByBedIdAndActiveTrue("ICU-BED-1")).thenAnswer(inv -> active.get() > 0);
        when(repository.save(any(IcuBedAllocation.class))).thenAnswer(inv -> {
            if (active.compareAndSet(0, 1)) {
                return inv.getArgument(0);
            }
            throw new IllegalStateException("Concurrent ICU bed allocation conflict");
        });

        ExecutorService pool = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger(0);
        for (int i = 0; i < 20; i++) {
            final int idx = i;
            pool.submit(() -> {
                try {
                    latch.await();
                    service.allocateBed("ICU-BED-1", "P-" + idx, "E-" + idx, "k-" + idx, "nurse1");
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

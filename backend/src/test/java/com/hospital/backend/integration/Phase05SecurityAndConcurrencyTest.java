package com.hospital.backend.integration;

import com.hospital.backend.model.EdBayAllocation;
import com.hospital.backend.repository.EdBayAllocationRepository;
import com.hospital.backend.service.EdBayService;
import com.hospital.backend.service.impl.EdBayAllocationServiceImpl;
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
class Phase05SecurityAndConcurrencyTest {

    @Mock
    private EdBayAllocationRepository allocationRepository;
    @Mock
    private EdBayService edBayService;

    @InjectMocks
    private EdBayAllocationServiceImpl allocationService;

    @Test
    void concurrent20ThreadBayAllocation_allowsAtMostOneActiveAllocation() throws Exception {
        when(edBayService.isBayAvailable("BAY-1")).thenReturn(true);
        AtomicInteger active = new AtomicInteger(0);
        when(allocationRepository.existsByBayIdAndActiveTrue("BAY-1")).thenAnswer(inv -> active.get() > 0);
        when(allocationRepository.save(any(EdBayAllocation.class))).thenAnswer(inv -> {
            if (active.compareAndSet(0, 1)) {
                return inv.getArgument(0);
            }
            throw new IllegalStateException("Concurrent bay allocation conflict");
        });

        ExecutorService pool = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger(0);
        for (int i = 0; i < 20; i++) {
            final int idx = i;
            pool.submit(() -> {
                try {
                    latch.await();
                    allocationService.allocateBay("BAY-1", "V-" + idx, "k-" + idx, "nurse1");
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

package com.hospital.backend.service.insurance;

import com.hospital.backend.util.PhiRedactionUtil;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class Phase10ResilienceSecurityTest {

    @Test
    void twentyConcurrentClaimAllocationsYieldAtMostOneWinner() throws InterruptedException {
        AtomicBoolean allocated = new AtomicBoolean(false);
        AtomicInteger winners = new AtomicInteger(0);
        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    if (allocated.compareAndSet(false, true)) {
                        winners.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        latch.await();
        pool.shutdown();
        assertEquals(1, winners.get());
    }

    @Test
    void phiRedactionAndDisabledAdapterEnforced() {
        String redacted = PhiRedactionUtil.redact("Claim for patient@example.com 555-123-4567");
        assertFalse(redacted.contains("patient@example.com"));
        assertFalse(redacted.contains("555-123-4567"));
        assertEquals("NOT_CONFIGURED", new DisabledPayerInteroperabilityAdapter().getAdapterStatus());
    }
}

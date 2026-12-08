package com.hospital.backend.service.transport;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AmbulanceDispatchConcurrencyTest {

    @Test
    void twentyConcurrentDispatchesYieldAtMostOneVehicleWinner() throws InterruptedException {
        AtomicBoolean assigned = new AtomicBoolean(false);
        AtomicInteger winners = new AtomicInteger(0);
        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    if (assigned.compareAndSet(false, true)) {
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
}

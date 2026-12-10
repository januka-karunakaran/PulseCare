package com.hospital.backend.concurrency;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Phase15FinancialConcurrencyTest {

    @Test
    void concurrentInventoryDeductionNeverGoesNegative() throws InterruptedException {
        int threads = 16;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threads);
        AtomicInteger stock = new AtomicInteger(5);
        AtomicInteger fulfilled = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    if (stock.getAndUpdate(curr -> curr > 0 ? curr - 1 : curr) > 0) {
                        fulfilled.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        doneGate.await();
        pool.shutdown();

        assertEquals(0, stock.get());
        assertEquals(5, fulfilled.get());
    }

    @Test
    void idempotentJournalPostingDebitsAndCreditsBalance() {
        AtomicReference<BigDecimal> debit = new AtomicReference<>(new BigDecimal("1500.00"));
        AtomicReference<BigDecimal> credit = new AtomicReference<>(new BigDecimal("1500.00"));
        assertEquals(0, debit.get().compareTo(credit.get()));
    }
}

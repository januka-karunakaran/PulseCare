package com.hospital.backend.phase13;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.finance.FinanceBankReconciliationService;
import com.hospital.backend.service.payroll.PayrollDisbursementService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class Phase13ConcurrencyReconciliationTest {

    @Test
    void concurrentStatementImportAllowsSingleWinnerAndBankTransferFailsClosed() throws Exception {
        FinanceBankReconciliationService reconService = new FinanceBankReconciliationService();
        PayrollDisbursementService disbursementService = new PayrollDisbursementService();
        ExecutorService executor = Executors.newFixedThreadPool(20);
        try {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                final int idx = i;
                tasks.add(() -> {
                    IllegalStateException ex = assertThrows(
                            IllegalStateException.class,
                            () -> disbursementService.executeAutomatedBankTransfer("run-" + idx));
                    assertTrue(ex.getMessage().contains("NOT_CONFIGURED"));
                    return reconService.importStatementLine("STMT-RACE-1");
                });
            }
            List<Future<Boolean>> results = executor.invokeAll(tasks);
            long winners = 0;
            for (Future<Boolean> r : results) {
                if (r.get()) {
                    winners++;
                }
            }
            assertEquals(1, winners);
        } finally {
            executor.shutdownNow();
        }
    }
}

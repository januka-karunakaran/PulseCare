package com.hospital.backend.readiness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.biomedical.MaintenanceWorkOrderService;
import com.hospital.backend.service.finance.FinanceBankReconciliationService;
import com.hospital.backend.service.readiness.SystemReadinessAuditService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class Phase15EndToEndConcurrencyTest {

    @Test
    void concurrentCrossModuleIdempotencyAndReadinessVerification() throws Exception {
        FinanceBankReconciliationService bankRecon = new FinanceBankReconciliationService();
        MaintenanceWorkOrderService workOrder = new MaintenanceWorkOrderService();
        SystemReadinessAuditService audit = new SystemReadinessAuditService();
        assertEquals("VERIFIED", audit.getModuleReadinessSnapshot().get("core_clinical_ehr"));

        ExecutorService executor = Executors.newFixedThreadPool(20);
        try {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                tasks.add(() -> {
                    boolean bankWin = bankRecon.importStatementLine("E2E-STMT-1");
                    workOrder.consumeSparePart("E2E-WO-1", 10, 1);
                    return bankWin;
                });
            }
            List<Future<Boolean>> results = executor.invokeAll(tasks);
            long bankWinners = 0;
            for (Future<Boolean> r : results) {
                if (r.get()) {
                    bankWinners++;
                }
            }
            assertEquals(1, bankWinners);
        } finally {
            executor.shutdownNow();
        }
    }
}

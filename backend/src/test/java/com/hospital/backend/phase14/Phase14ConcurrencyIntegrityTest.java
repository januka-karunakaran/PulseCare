package com.hospital.backend.phase14;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.biomedical.MaintenanceWorkOrderService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class Phase14ConcurrencyIntegrityTest {

    @Test
    void concurrentSparePartsConsumptionIsIdempotent() throws Exception {
        MaintenanceWorkOrderService service = new MaintenanceWorkOrderService();
        ExecutorService executor = Executors.newFixedThreadPool(20);
        try {
            List<Callable<Integer>> tasks = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                tasks.add(() -> service.consumeSparePart("WO-IDEM-1", 10, 2));
            }
            List<Future<Integer>> results = executor.invokeAll(tasks);
            long decremented = 0;
            for (Future<Integer> r : results) {
                if (r.get() == 8) {
                    decremented++;
                }
            }
            assertEquals(1, decremented);
        } finally {
            executor.shutdownNow();
        }
    }
}

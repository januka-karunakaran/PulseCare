package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.portal.FailClosedTelehealthMediaAdapter;
import com.hospital.backend.util.PhiRedactionUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class Phase12ResilienceSecurityTest {

    @Test
    void concurrentTelehealthMediaGateAndPhiRedactionRemainConsistent() throws Exception {
        FailClosedTelehealthMediaAdapter mediaAdapter = new FailClosedTelehealthMediaAdapter();
        ExecutorService executor = Executors.newFixedThreadPool(20);
        try {
            List<Callable<Boolean>> tasks = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                final int idx = i;
                tasks.add(() -> {
                    String redacted = PhiRedactionUtil.redact("Patient " + idx + " email p" + idx + "@example.com");
                    assertFalse(redacted.contains("p" + idx + "@example.com"));
                    assertTrue(redacted.contains("[REDACTED_EMAIL]"));
                    IllegalStateException ex = assertThrows(
                            IllegalStateException.class,
                            () -> mediaAdapter.createJoinGrant("apt-" + idx, "user-" + idx, "PATIENT"));
                    assertTrue(ex.getMessage().contains("NOT_CONFIGURED"));
                    return true;
                });
            }
            List<Future<Boolean>> results = executor.invokeAll(tasks);
            assertEquals(20, results.size());
            for (Future<Boolean> result : results) {
                assertTrue(result.get());
            }
        } finally {
            executor.shutdownNow();
        }
    }
}

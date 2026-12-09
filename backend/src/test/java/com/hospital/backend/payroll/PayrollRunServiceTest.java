package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import com.hospital.backend.service.payroll.PayrollRunService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayrollRunServiceTest {

    @Test
    void enforcesDatabaseBackedIdempotencyOnRunGeneration() {
        PayrollRunRepository repo = mock(PayrollRunRepository.class);
        PayrollRunService service = new PayrollRunService(repo);
        PayrollRun existing = PayrollRun.builder().id("run-1").idempotencyKey("idem-1").status("CALCULATED").build();
        when(repo.findByIdempotencyKey("idem-1")).thenReturn(Optional.of(existing));

        PayrollRun result = service.createRun("2026-12", "fac-1", "prep-1", "idem-1");
        assertEquals("run-1", result.getId());
    }
}

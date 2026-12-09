package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollAdjustmentRepository;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import com.hospital.backend.service.payroll.PayrollAdjustmentService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayrollAdjustmentServiceTest {

    @Test
    void createsCompensatingAdjustmentForFinalizedRun() {
        PayrollRunRepository runRepo = mock(PayrollRunRepository.class);
        PayrollAdjustmentRepository adjRepo = mock(PayrollAdjustmentRepository.class);
        when(adjRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(runRepo.findById("run-1")).thenReturn(Optional.of(
                PayrollRun.builder().id("run-1").status("FINALIZED_LOCKED").build()));

        PayrollAdjustmentService service = new PayrollAdjustmentService(runRepo, adjRepo);
        var adj = service.createCompensatingAdjustment(
                "run-1", "emp-1", "ARREARS", new BigDecimal("5000.00"), "Retroactive increment");
        assertEquals("ARREARS", adj.getAdjustmentType());
    }
}

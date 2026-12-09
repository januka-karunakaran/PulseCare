package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import com.hospital.backend.service.payroll.PayrollApprovalService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayrollApprovalServiceTest {

    @Test
    void enforcesMakerCheckerSegregation() {
        PayrollRunRepository repo = mock(PayrollRunRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PayrollApprovalService service = new PayrollApprovalService(repo);

        PayrollRun run = PayrollRun.builder()
                .id("run-1")
                .preparedByStaffId("prep-1")
                .status("CALCULATED")
                .build();
        when(repo.findById("run-1")).thenReturn(Optional.of(run));

        assertThrows(SecurityException.class, () -> service.approveRun("run-1", "prep-1"));
        assertEquals("APPROVED", service.approveRun("run-1", "checker-1").getStatus());
    }
}

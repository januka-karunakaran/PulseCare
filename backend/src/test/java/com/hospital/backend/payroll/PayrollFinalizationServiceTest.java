package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import com.hospital.backend.service.payroll.PayrollFinalizationService;
import com.hospital.backend.service.payroll.PayrollStatutoryPolicyService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayrollFinalizationServiceTest {

    @Test
    void blocksUnapprovedOrDuplicateFinalization() {
        PayrollRunRepository repo = mock(PayrollRunRepository.class);
        PayrollStatutoryPolicyService policyService = mock(PayrollStatutoryPolicyService.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PayrollFinalizationService service = new PayrollFinalizationService(repo, policyService);

        PayrollRun draft = PayrollRun.builder().id("run-1").facilityId("fac-1").status("DRAFT").build();
        when(repo.findById("run-1")).thenReturn(Optional.of(draft));
        assertThrows(IllegalStateException.class, () -> service.finalizeRun("run-1"));

        draft.setStatus("APPROVED");
        assertEquals("FINALIZED_LOCKED", service.finalizeRun("run-1").getStatus());
        assertThrows(IllegalStateException.class, () -> service.finalizeRun("run-1"));
    }
}

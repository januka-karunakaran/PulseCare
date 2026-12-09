package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import com.hospital.backend.service.finance.FinanceJournalService;
import com.hospital.backend.service.finance.FinancePayrollIntegrationService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FinancePayrollIntegrationServiceTest {

    @Test
    void blocksPostingBeforeFinalizedLocked() {
        PayrollRunRepository runRepo = mock(PayrollRunRepository.class);
        FinanceJournalService journalService = mock(FinanceJournalService.class);
        FinancePayrollIntegrationService service = new FinancePayrollIntegrationService(runRepo, journalService);

        PayrollRun run = PayrollRun.builder().id("run-1").facilityId("fac-1").status("APPROVED").build();
        when(runRepo.findById("run-1")).thenReturn(Optional.of(run));
        assertThrows(IllegalStateException.class, () -> service.postFinalizedPayroll(
                "run-1", "2026-12", new BigDecimal("1000.00"), new BigDecimal("200.00"), new BigDecimal("800.00")));

        run.setStatus("FINALIZED_LOCKED");
        service.postFinalizedPayroll(
                "run-1", "2026-12", new BigDecimal("1000.00"), new BigDecimal("200.00"), new BigDecimal("800.00"));
        verify(journalService).postJournal(org.mockito.ArgumentMatchers.any());
    }
}

package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinancePayrollIntegrationService {

    private final PayrollRunRepository runRepository;
    private final FinanceJournalService journalService;

    public FinanceJournalEntry postFinalizedPayroll(
            String runId,
            String periodCode,
            BigDecimal grossExpenseLkr,
            BigDecimal statutoryLiabilityLkr,
            BigDecimal netPayableLkr) {
        PayrollRun run = runRepository.findById(runId)
                .orElseThrow(() -> new IllegalArgumentException("PayrollRun not found"));
        if (!"FINALIZED_LOCKED".equals(run.getStatus())) {
            throw new IllegalStateException("Cannot post payroll journal before FINALIZED_LOCKED");
        }
        FinanceJournalEntry entry = FinanceJournalEntry.builder()
                .facilityId(run.getFacilityId())
                .periodCode(periodCode)
                .sourceType("PAYROLL_RUN")
                .sourceRefId(runId)
                .idempotencyKey("PAYROLL-" + runId)
                .lines(List.of(
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("5100-SAL-EXP").debitLkr(grossExpenseLkr).creditLkr(BigDecimal.ZERO).build(),
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("2200-STAT-LIAB").debitLkr(BigDecimal.ZERO).creditLkr(statutoryLiabilityLkr).build(),
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("2210-NET-PAYABLE").debitLkr(BigDecimal.ZERO).creditLkr(netPayableLkr).build()))
                .build();
        return journalService.postJournal(entry);
    }
}

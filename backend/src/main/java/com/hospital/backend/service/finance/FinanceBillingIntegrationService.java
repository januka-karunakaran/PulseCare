package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinanceBillingIntegrationService {

    private final FinanceJournalService journalService;

    public FinanceJournalEntry postFinalizedInvoice(
            String facilityId,
            String periodCode,
            String invoiceId,
            BigDecimal amountLkr,
            boolean finalized) {
        if (!finalized) {
            throw new IllegalStateException("Cannot recognize revenue for unfinalized invoice");
        }
        FinanceJournalEntry entry = FinanceJournalEntry.builder()
                .facilityId(facilityId)
                .periodCode(periodCode)
                .sourceType("PATIENT_INVOICE")
                .sourceRefId(invoiceId)
                .idempotencyKey("INV-" + invoiceId)
                .lines(List.of(
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("1200-AR").debitLkr(amountLkr).creditLkr(BigDecimal.ZERO).build(),
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("4000-REV").debitLkr(BigDecimal.ZERO).creditLkr(amountLkr).build()))
                .build();
        return journalService.postJournal(entry);
    }
}

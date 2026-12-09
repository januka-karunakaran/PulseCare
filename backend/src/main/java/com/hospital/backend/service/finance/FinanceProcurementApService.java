package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinanceProcurementApService {

    private final FinanceJournalService journalService;

    public FinanceJournalEntry recognizeSupplierInvoice(
            String facilityId,
            String periodCode,
            String supplierInvoiceId,
            String grnRefId,
            BigDecimal amountLkr) {
        if (grnRefId == null || grnRefId.isBlank()) {
            throw new IllegalStateException("GRN reference is required before recognizing supplier AP");
        }
        FinanceJournalEntry entry = FinanceJournalEntry.builder()
                .facilityId(facilityId)
                .periodCode(periodCode)
                .sourceType("SUPPLIER_INVOICE")
                .sourceRefId(supplierInvoiceId)
                .idempotencyKey("AP-INV-" + supplierInvoiceId)
                .lines(List.of(
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("1300-INV").debitLkr(amountLkr).creditLkr(BigDecimal.ZERO).build(),
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("2100-AP").debitLkr(BigDecimal.ZERO).creditLkr(amountLkr).build()))
                .build();
        return journalService.postJournal(entry);
    }
}

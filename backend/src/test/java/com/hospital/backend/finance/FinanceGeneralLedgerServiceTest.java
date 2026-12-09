package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import com.hospital.backend.service.finance.FinanceGeneralLedgerService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FinanceGeneralLedgerServiceTest {

    @Test
    void computesFacilityScopedTrialBalance() {
        FinanceGeneralLedgerService service = new FinanceGeneralLedgerService();
        FinanceJournalEntry e1 = FinanceJournalEntry.builder()
                .facilityId("fac-1")
                .status("POSTED")
                .lines(List.of(
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("1000").debitLkr(new BigDecimal("500.00")).creditLkr(BigDecimal.ZERO).build(),
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("4000").debitLkr(BigDecimal.ZERO).creditLkr(new BigDecimal("500.00")).build()))
                .build();
        FinanceJournalEntry otherFac = FinanceJournalEntry.builder()
                .facilityId("fac-2")
                .status("POSTED")
                .lines(List.of(
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("1000").debitLkr(new BigDecimal("999.00")).creditLkr(BigDecimal.ZERO).build()))
                .build();

        Map<String, BigDecimal> tb = service.computeTrialBalanceTotals("fac-1", List.of(e1, otherFac));
        assertEquals(new BigDecimal("500.00"), tb.get("totalDebitsLkr"));
        assertEquals(new BigDecimal("500.00"), tb.get("totalCreditsLkr"));
    }
}

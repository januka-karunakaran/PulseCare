package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import com.hospital.backend.repository.finance.FinanceJournalEntryRepository;
import com.hospital.backend.service.finance.AccountingPeriodService;
import com.hospital.backend.service.finance.FinanceJournalService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class FinanceJournalServiceTest {

    @Test
    void enforcesBalancedDebitsAndCredits() {
        FinanceJournalEntryRepository repo = mock(FinanceJournalEntryRepository.class);
        AccountingPeriodService periodService = mock(AccountingPeriodService.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        FinanceJournalService service = new FinanceJournalService(repo, periodService);

        FinanceJournalEntry unbalanced = FinanceJournalEntry.builder()
                .facilityId("fac-1")
                .periodCode("2026-12")
                .idempotencyKey("j-1")
                .lines(List.of(
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("1000").debitLkr(new BigDecimal("100.00")).creditLkr(BigDecimal.ZERO).build(),
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("4000").debitLkr(BigDecimal.ZERO).creditLkr(new BigDecimal("90.00")).build()))
                .build();
        assertThrows(IllegalStateException.class, () -> service.postJournal(unbalanced));

        FinanceJournalEntry balanced = FinanceJournalEntry.builder()
                .facilityId("fac-1")
                .periodCode("2026-12")
                .idempotencyKey("j-2")
                .lines(List.of(
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("1000").debitLkr(new BigDecimal("100.00")).creditLkr(BigDecimal.ZERO).build(),
                        FinanceJournalEntry.JournalLine.builder()
                                .accountCode("4000").debitLkr(BigDecimal.ZERO).creditLkr(new BigDecimal("100.00")).build()))
                .build();
        assertEquals("POSTED", service.postJournal(balanced).getStatus());
    }
}

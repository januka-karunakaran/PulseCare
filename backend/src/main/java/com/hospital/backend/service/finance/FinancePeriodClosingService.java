package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.AccountingPeriod;
import com.hospital.backend.model.finance.FinanceJournalEntry;
import com.hospital.backend.repository.finance.AccountingPeriodRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinancePeriodClosingService {

    private final AccountingPeriodRepository periodRepository;
    private final FinanceJournalService journalService;

    public AccountingPeriod closePeriod(String periodCode, String facilityId, BigDecimal totalDebits, BigDecimal totalCredits) {
        if (totalDebits.compareTo(totalCredits) != 0) {
            throw new IllegalStateException("Cannot close period with unbalanced trial balance");
        }
        AccountingPeriod period = periodRepository.findByPeriodCodeAndFacilityId(periodCode, facilityId)
                .orElseThrow(() -> new IllegalArgumentException("Accounting period not found"));
        period.setStatus("CLOSED");
        return periodRepository.save(period);
    }

    public FinanceJournalEntry reverseJournal(FinanceJournalEntry original, String reversalPeriodCode) {
        List<FinanceJournalEntry.JournalLine> reversedLines = original.getLines().stream()
                .map(l -> FinanceJournalEntry.JournalLine.builder()
                        .accountCode(l.getAccountCode())
                        .debitLkr(l.getCreditLkr())
                        .creditLkr(l.getDebitLkr())
                        .build())
                .toList();
        FinanceJournalEntry reversal = FinanceJournalEntry.builder()
                .facilityId(original.getFacilityId())
                .periodCode(reversalPeriodCode)
                .sourceType("REVERSAL")
                .sourceRefId(original.getId())
                .idempotencyKey("REV-" + original.getId())
                .lines(reversedLines)
                .build();
        return journalService.postJournal(reversal);
    }
}

package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import com.hospital.backend.repository.finance.FinanceJournalEntryRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinanceJournalService {

    private final FinanceJournalEntryRepository repository;
    private final AccountingPeriodService periodService;

    public FinanceJournalEntry postJournal(FinanceJournalEntry entry) {
        Optional<FinanceJournalEntry> existing = repository.findByIdempotencyKey(entry.getIdempotencyKey());
        if (existing.isPresent()) {
            return existing.get();
        }
        periodService.requireOpenPeriod(entry.getPeriodCode(), entry.getFacilityId());
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;
        for (FinanceJournalEntry.JournalLine line : entry.getLines()) {
            BigDecimal d = line.getDebitLkr() == null ? BigDecimal.ZERO : line.getDebitLkr();
            BigDecimal c = line.getCreditLkr() == null ? BigDecimal.ZERO : line.getCreditLkr();
            if (d.compareTo(BigDecimal.ZERO) < 0 || c.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Journal line amounts must be non-negative");
            }
            totalDebits = totalDebits.add(d);
            totalCredits = totalCredits.add(c);
        }
        if (totalDebits.compareTo(BigDecimal.ZERO) <= 0 || totalDebits.compareTo(totalCredits) != 0) {
            throw new IllegalStateException("Unbalanced journal entry: debits must equal credits");
        }
        entry.setStatus("POSTED");
        entry.setPostedAtUtc(Instant.now());
        return repository.save(entry);
    }
}

package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.FinanceJournalEntry;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FinanceGeneralLedgerService {

    public Map<String, BigDecimal> computeTrialBalanceTotals(String facilityId, List<FinanceJournalEntry> entries) {
        BigDecimal debits = BigDecimal.ZERO;
        BigDecimal credits = BigDecimal.ZERO;
        for (FinanceJournalEntry entry : entries) {
            if (!facilityId.equals(entry.getFacilityId()) || !"POSTED".equals(entry.getStatus())) {
                continue;
            }
            for (FinanceJournalEntry.JournalLine line : entry.getLines()) {
                debits = debits.add(line.getDebitLkr() == null ? BigDecimal.ZERO : line.getDebitLkr());
                credits = credits.add(line.getCreditLkr() == null ? BigDecimal.ZERO : line.getCreditLkr());
            }
        }
        return Map.of("totalDebitsLkr", debits, "totalCreditsLkr", credits);
    }
}

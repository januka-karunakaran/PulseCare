package com.hospital.backend.service.finance;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class FinanceBankReconciliationService {

    private final Set<String> importedStatementLines = ConcurrentHashMap.newKeySet();

    public String getLiveBankFeedStatus() {
        return "NOT_CONFIGURED";
    }

    public boolean importStatementLine(String statementLineId) {
        if (statementLineId == null || statementLineId.isBlank()) {
            throw new IllegalArgumentException("statementLineId is required");
        }
        return importedStatementLines.add(statementLineId);
    }
}

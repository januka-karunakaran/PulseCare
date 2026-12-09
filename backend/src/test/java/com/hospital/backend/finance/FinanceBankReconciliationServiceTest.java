package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.finance.FinanceBankReconciliationService;
import org.junit.jupiter.api.Test;

class FinanceBankReconciliationServiceTest {

    @Test
    void preventsDuplicateStatementLinesAndReportsNotConfiguredLiveFeed() {
        FinanceBankReconciliationService service = new FinanceBankReconciliationService();
        assertEquals("NOT_CONFIGURED", service.getLiveBankFeedStatus());
        assertTrue(service.importStatementLine("STMT-001"));
        assertFalse(service.importStatementLine("STMT-001"));
    }
}

package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.finance.FinanceBudgetReportService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FinanceBudgetReportServiceTest {

    @Test
    void computesVarianceAndEscapesCsvFormulaInjection() {
        FinanceBudgetReportService service = new FinanceBudgetReportService();
        assertEquals(new BigDecimal("2500.00"),
                service.computeBudgetVariance(new BigDecimal("10000.00"), new BigDecimal("7500.00")).get("varianceLkr"));
        assertEquals("'=SUM(A1:A2)", service.sanitizeCsvCell("=SUM(A1:A2)"));
    }
}

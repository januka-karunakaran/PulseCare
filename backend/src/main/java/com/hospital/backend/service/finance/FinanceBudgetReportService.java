package com.hospital.backend.service.finance;

import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FinanceBudgetReportService {

    public Map<String, BigDecimal> computeBudgetVariance(BigDecimal budgetLkr, BigDecimal actualPostedLkr) {
        BigDecimal budget = budgetLkr == null ? BigDecimal.ZERO : budgetLkr;
        BigDecimal actual = actualPostedLkr == null ? BigDecimal.ZERO : actualPostedLkr;
        return Map.of(
                "budgetLkr", budget,
                "actualPostedLkr", actual,
                "varianceLkr", budget.subtract(actual)
        );
    }

    public String sanitizeCsvCell(String value) {
        if (value == null) {
            return "";
        }
        if (value.startsWith("=") || value.startsWith("+") || value.startsWith("-") || value.startsWith("@")) {
            return "'" + value;
        }
        return value;
    }
}

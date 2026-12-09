package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollStatutoryPolicy;
import com.hospital.backend.service.payroll.PayrollCalculationEngine;
import com.hospital.backend.service.payroll.PayrollStatutoryPolicyService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PayrollCalculationEngineTest {

    @Test
    void calculatesDeterministicBigDecimalBreakdownWithoutDeductingEmployerContributions() {
        PayrollStatutoryPolicyService policyService = mock(PayrollStatutoryPolicyService.class);
        when(policyService.requireVerifiedPolicy("fac-1")).thenReturn(PayrollStatutoryPolicy.builder()
                .epfEmployeeRate(new BigDecimal("0.08"))
                .epfEmployerRate(new BigDecimal("0.12"))
                .etfEmployerRate(new BigDecimal("0.03"))
                .build());

        PayrollCalculationEngine engine = new PayrollCalculationEngine(policyService);
        Map<String, BigDecimal> res = engine.calculate(
                "fac-1", new BigDecimal("100000.00"), new BigDecimal("10000.00"), new BigDecimal("2000.00"));

        assertEquals(new BigDecimal("110000.00"), res.get("grossSalary"));
        assertEquals(new BigDecimal("8000.00"), res.get("employeeEpf"));
        assertEquals(new BigDecimal("100000.00"), res.get("netSalary"));
        assertEquals(new BigDecimal("125000.00"), res.get("totalEmployerCost"));
    }
}

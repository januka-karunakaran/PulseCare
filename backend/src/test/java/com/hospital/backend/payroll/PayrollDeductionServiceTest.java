package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.model.payroll.PayrollDeductionRule;
import com.hospital.backend.service.payroll.PayrollDeductionService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PayrollDeductionServiceTest {

    @Test
    void rejectsUnauthorizedDeductionAndNegativeNetPay() {
        PayrollDeductionService service = new PayrollDeductionService();
        PayrollDeductionRule unauth = PayrollDeductionRule.builder()
                .amountLkr(new BigDecimal("1000.00"))
                .authorized(false)
                .build();
        assertThrows(SecurityException.class,
                () -> service.applyAuthorizedDeduction(new BigDecimal("50000.00"), unauth));

        PayrollDeductionRule excessive = PayrollDeductionRule.builder()
                .amountLkr(new BigDecimal("60000.00"))
                .authorized(true)
                .build();
        assertThrows(IllegalStateException.class,
                () -> service.applyAuthorizedDeduction(new BigDecimal("50000.00"), excessive));

        PayrollDeductionRule valid = PayrollDeductionRule.builder()
                .amountLkr(new BigDecimal("5000.00"))
                .authorized(true)
                .build();
        assertEquals(new BigDecimal("45000.00"),
                service.applyAuthorizedDeduction(new BigDecimal("50000.00"), valid));
    }
}

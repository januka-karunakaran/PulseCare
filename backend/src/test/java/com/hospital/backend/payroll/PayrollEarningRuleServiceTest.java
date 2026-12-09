package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.payroll.PayrollEarningRule;
import com.hospital.backend.repository.payroll.PayrollEarningRuleRepository;
import com.hospital.backend.service.payroll.PayrollEarningRuleService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PayrollEarningRuleServiceTest {

    @Test
    void rejectsNegativeEarningAmount() {
        PayrollEarningRuleService service = new PayrollEarningRuleService(mock(PayrollEarningRuleRepository.class));
        PayrollEarningRule rule = PayrollEarningRule.builder()
                .ruleCode("OT-01")
                .defaultAmountLkr(new BigDecimal("-50.00"))
                .build();
        assertThrows(IllegalArgumentException.class, () -> service.saveRule(rule));
    }
}

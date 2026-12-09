package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollEarningRule;
import com.hospital.backend.repository.payroll.PayrollEarningRuleRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollEarningRuleService {

    private final PayrollEarningRuleRepository repository;

    public PayrollEarningRule saveRule(PayrollEarningRule rule) {
        if (rule.getDefaultAmountLkr() != null && rule.getDefaultAmountLkr().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Earning rule amount cannot be negative");
        }
        return repository.save(rule);
    }
}

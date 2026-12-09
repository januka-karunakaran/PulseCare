package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollDeductionRule;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class PayrollDeductionService {

    public BigDecimal applyAuthorizedDeduction(BigDecimal grossPay, PayrollDeductionRule deduction) {
        if (!deduction.isAuthorized()) {
            throw new SecurityException("Unauthorized payroll deduction rejected");
        }
        if (deduction.getAmountLkr() == null || deduction.getAmountLkr().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Deduction amount must be non-negative");
        }
        BigDecimal net = grossPay.subtract(deduction.getAmountLkr());
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Deduction would result in negative net pay; route for review");
        }
        return net;
    }
}

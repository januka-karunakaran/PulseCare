package com.hospital.backend.service.insurance;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class RemittanceAllocationService {

    public BigDecimal allocate(BigDecimal remainingBalance, BigDecimal paymentAmount) {
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Allocation amount must be positive");
        }
        if (paymentAmount.compareTo(remainingBalance) > 0) {
            throw new IllegalStateException("Overpayment allocation blocked; hold excess in suspense");
        }
        return remainingBalance.subtract(paymentAmount).setScale(2, RoundingMode.HALF_UP);
    }
}

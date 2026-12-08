package com.hospital.backend.service.insurance;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ClaimRefundReversalService {

    public BigDecimal approveRefund(BigDecimal availableOverpayment, BigDecimal refundAmount, String requester, String approver) {
        if (approver == null || approver.isBlank() || approver.equals(requester)) {
            throw new SecurityException("Maker-checker approval required for refund");
        }
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0 || refundAmount.compareTo(availableOverpayment) > 0) {
            throw new IllegalStateException("Refund amount exceeds available overpayment");
        }
        return availableOverpayment.subtract(refundAmount);
    }
}

package com.hospital.backend.service.insurance;

import com.hospital.backend.dto.insurance.ProvisionalBenefitEstimateDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ProvisionalBenefitEstimateService {

    public ProvisionalBenefitEstimateDTO estimate(BigDecimal totalCharge, BigDecimal deductible, BigDecimal cap) {
        BigDecimal afterDeductible = totalCharge.subtract(deductible).max(BigDecimal.ZERO);
        BigDecimal payerShare = afterDeductible.min(cap).setScale(2, RoundingMode.HALF_UP);
        BigDecimal patientShare = totalCharge.subtract(payerShare).setScale(2, RoundingMode.HALF_UP);
        return new ProvisionalBenefitEstimateDTO(payerShare, patientShare, "LKR", "PROVISIONAL_NOT_GUARANTEED");
    }
}

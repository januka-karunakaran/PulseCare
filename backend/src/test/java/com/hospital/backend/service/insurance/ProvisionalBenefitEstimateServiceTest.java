package com.hospital.backend.service.insurance;

import com.hospital.backend.dto.insurance.ProvisionalBenefitEstimateDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProvisionalBenefitEstimateServiceTest {
    private final ProvisionalBenefitEstimateService service = new ProvisionalBenefitEstimateService();

    @Test
    void labelsEstimateAsProvisionalNotGuaranteed() {
        ProvisionalBenefitEstimateDTO dto = service.estimate(
            new BigDecimal("1000.00"), new BigDecimal("100.00"), new BigDecimal("800.00")
        );
        assertEquals("PROVISIONAL_NOT_GUARANTEED", dto.label());
        assertEquals(new BigDecimal("800.00"), dto.estimatedPayerShare());
        assertEquals(new BigDecimal("200.00"), dto.estimatedPatientShare());
    }
}

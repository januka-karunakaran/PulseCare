package com.hospital.backend.service.insurance;

import com.hospital.backend.dto.insurance.PatientInsuranceStatementDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatientStatementServiceTest {
    private final PatientStatementService service = new PatientStatementService();

    @Test
    void distinguishesProvisionalVsFinalStatement() {
        PatientInsuranceStatementDTO prov = service.buildStatement("INV-1", BigDecimal.ZERO, new BigDecimal("100.00"), false);
        assertEquals("PROVISIONAL", prov.statementStatus());
    }
}

package com.hospital.backend.service.insurance;

import com.hospital.backend.dto.insurance.PatientInsuranceStatementDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PatientStatementService {

    public PatientInsuranceStatementDTO buildStatement(String invoiceId, BigDecimal payerAdjudicated, BigDecimal patientResp, boolean finalized) {
        return new PatientInsuranceStatementDTO(
            invoiceId,
            payerAdjudicated,
            patientResp,
            "LKR",
            finalized ? "FINAL" : "PROVISIONAL"
        );
    }
}

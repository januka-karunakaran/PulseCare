package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "insurance_benefit_plans")
public class InsuranceBenefitPlan {
    @Id
    private String id;

    @Indexed(unique = true)
    private String planCode;

    private String payerCode;
    private String version = "v1";
    private String currency = "LKR";
    private BigDecimal annualCap;
    private BigDecimal deductible;
    private boolean frozen = false;
}

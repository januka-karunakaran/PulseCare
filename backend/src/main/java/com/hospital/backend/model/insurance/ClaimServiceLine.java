package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "insurance_claim_lines")
public class ClaimServiceLine {
    @Id
    private String id;
    private String claimNumber;
    private String codeSystem;
    private String code;
    private String attestedBy;
    private BigDecimal lineAmount;
}

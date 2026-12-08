package com.hospital.backend.model.insurance;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@Document(collection = "insurance_contract_tariffs")
public class PayerContractTariff {
    @Id
    private String id;

    @Indexed(unique = true)
    private String contractCode;

    private String payerCode;
    private String facilityId;
    private String serviceCategory;
    private BigDecimal negotiatedRate;
    private String currency = "LKR";
    private boolean frozen = false;
}

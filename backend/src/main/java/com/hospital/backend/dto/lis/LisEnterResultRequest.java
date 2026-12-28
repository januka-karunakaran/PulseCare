package com.hospital.backend.dto.lis;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LisEnterResultRequest {

    @NotBlank(message = "Specimen ID is required")
    private String specimenId;

    @NotBlank(message = "Test code is required")
    private String testCode;

    @NotBlank(message = "Result type is required (NUMERIC or TEXT)")
    private String resultType;

    private Double numericValue;
    private String textValue;
    private String unit;
    private String method;
    private String processingRecordId;
    private String notes;
}

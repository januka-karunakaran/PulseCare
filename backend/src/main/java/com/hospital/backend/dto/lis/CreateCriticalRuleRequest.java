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
public class CreateCriticalRuleRequest {

    @NotBlank(message = "Test code is required")
    private String testCode;

    @NotBlank(message = "Unit is required")
    private String unit;

    private Double criticalLow;
    private Double criticalHigh;
    private String criticalTextMatch;
    private String governanceReference;
}

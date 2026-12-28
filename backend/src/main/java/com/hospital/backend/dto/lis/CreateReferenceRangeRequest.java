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
public class CreateReferenceRangeRequest {

    @NotBlank(message = "Test code is required")
    private String testCode;

    private String sex;
    private Integer ageMinDays;
    private Integer ageMaxDays;
    private String specimenType;
    private String method;

    @NotBlank(message = "Unit is required")
    private String unit;

    private Double lowNormal;
    private Double highNormal;
    private String displayText;
}

package com.hospital.backend.dto.lis;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecordQcRequest {

    @NotBlank(message = "Test code is required")
    private String testCode;

    @NotBlank(message = "Instrument ID is required")
    private String instrumentId;

    @NotBlank(message = "Control material lot is required")
    private String controlMaterialLot;

    private String controlLevel;

    @NotNull(message = "Measured value is required")
    private Double measuredValue;

    @NotBlank(message = "Unit is required")
    private String unit;

    @NotNull(message = "Acceptable minimum is required")
    private Double acceptableMin;

    @NotNull(message = "Acceptable maximum is required")
    private Double acceptableMax;

    private Instant expiresAt;
    private String notes;
}

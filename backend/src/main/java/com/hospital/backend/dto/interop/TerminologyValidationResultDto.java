package com.hospital.backend.dto.interop;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerminologyValidationResultDto {
    private boolean configured;
    private boolean validated;
    private String system;
    private String code;
    private String status; // TERMINOLOGY_PROVIDER_UNAVAILABLE, VALID, INVALID
    private String message;
}

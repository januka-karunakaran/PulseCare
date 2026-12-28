package com.hospital.backend.dto.lis;

import com.hospital.backend.enums.lis.LisAnalyzerProviderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzerProviderStatusDto {
    private LisAnalyzerProviderStatus status;
    private boolean configured;
    private String protocol;
    private String message;
}

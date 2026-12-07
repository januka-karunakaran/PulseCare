package com.hospital.backend.dto.icu;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IcuCensusSummaryDTO {
    private long totalBeds;
    private String dataStatus; // COMPLETE, UNAVAILABLE
}

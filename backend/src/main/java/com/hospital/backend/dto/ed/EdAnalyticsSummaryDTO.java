package com.hospital.backend.dto.ed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EdAnalyticsSummaryDTO {
    private long totalVisits;
    private String dataStatus; // COMPLETE, UNAVAILABLE
}

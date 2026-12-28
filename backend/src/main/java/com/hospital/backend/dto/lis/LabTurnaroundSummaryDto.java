package com.hospital.backend.dto.lis;

import com.hospital.backend.enums.lis.LisDepartment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabTurnaroundSummaryDto {

    private LisDepartment department;
    private int totalOrdersEvaluated;
    private int ordersWithCompleteTimestamps;
    private int ordersWithMissingTimestamps;
    private Double averageTotalTatMinutes;
    private List<OrderTatEntry> entries;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderTatEntry {
        private String labOrderId;
        private String orderNumber;
        private Long orderToCollectMinutes;
        private Long collectToAccessionMinutes;
        private Long accessionToReleaseMinutes;
        private Long totalOrderToReleaseMinutes;
        private String dataCompleteness; // COMPLETE or INCOMPLETE_TIMESTAMPS
    }
}

package com.hospital.backend.dto.rostering;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentCoverageReportDTO {
    private String department;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalScheduledShifts;
    private int totalUnderstaffedSlots;
    private double overallCoveragePercentage;
    private List<DailyCoverageDTO> dailyBreakdown;
    private List<OnCallStaffDTO> onCallRoster;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyCoverageDTO {
        private LocalDate date;
        private int requiredHeadcount;
        private int actualScheduledHeadcount;
        private boolean understaffed;
        private List<String> scheduledStaffNames;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OnCallStaffDTO {
        private String staffName;
        private String employeeCode;
        private String role;
        private LocalDate date;
        private String contactPhone;
    }
}

package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.DepartmentCoverageReportDTO;

import java.time.LocalDate;

public interface RosteringAnalyticsService {

    DepartmentCoverageReportDTO generateDepartmentCoverageReport(String department, LocalDate startDate, LocalDate endDate);

    int dispatchUpcomingShiftReminders(int lookaheadHours);
}

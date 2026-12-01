package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.dto.rostering.DepartmentCoverageReportDTO;
import com.hospital.backend.service.RosteringAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/rostering/analytics")
@RequiredArgsConstructor
public class RosteringAnalyticsController {

    private final RosteringAnalyticsService analyticsService;

    @GetMapping("/coverage/department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<DepartmentCoverageReportDTO>> getDepartmentCoverage(
            @PathVariable String department,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        DepartmentCoverageReportDTO report = analyticsService.generateDepartmentCoverageReport(department, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Department coverage report generated", report));
    }

    @PostMapping("/reminders/dispatch")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<Integer>> dispatchShiftReminders(
            @RequestParam(defaultValue = "24") int lookaheadHours) {
        int queued = analyticsService.dispatchUpcomingShiftReminders(lookaheadHours);
        return ResponseEntity.ok(ApiResponse.success("Shift reminders dispatched to outbox", queued));
    }
}

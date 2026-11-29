package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.dto.rostering.AssignShiftRequest;
import com.hospital.backend.dto.rostering.ShiftConflictResult;
import com.hospital.backend.model.RosterPeriod;
import com.hospital.backend.model.ShiftAssignment;
import com.hospital.backend.model.ShiftTemplate;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ShiftRosterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rostering/shifts")
@RequiredArgsConstructor
public class ShiftRosterController {

    private final ShiftRosterService rosterService;
    private final AuthorizationService authz;

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<ShiftTemplate>> createTemplate(
            @Valid @RequestBody ShiftTemplate template) {
        ShiftTemplate created = rosterService.createShiftTemplate(template);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Shift template created successfully", created));
    }

    @GetMapping("/templates/department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<List<ShiftTemplate>>> getTemplatesByDepartment(
            @PathVariable String department) {
        List<ShiftTemplate> templates = rosterService.getShiftTemplatesByDepartment(department);
        return ResponseEntity.ok(ApiResponse.success("Shift templates retrieved", templates));
    }

    @PostMapping("/periods")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<RosterPeriod>> createPeriod(
            @Valid @RequestBody RosterPeriod period) {
        RosterPeriod created = rosterService.createRosterPeriod(period);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Roster period created successfully", created));
    }

    @PostMapping("/validate-conflict")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<ShiftConflictResult>> validateConflict(
            @RequestParam String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Instant startDateTime,
            @RequestParam Instant endDateTime) {
        ShiftConflictResult result = rosterService.validateShiftConflicts(userId, date, startDateTime, endDateTime);
        return ResponseEntity.ok(ApiResponse.success("Shift conflict evaluation completed", result));
    }

    @PostMapping("/assignments")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<ShiftAssignment>> assignShift(
            @Valid @RequestBody AssignShiftRequest request) {
        ShiftAssignment assignment = rosterService.assignShift(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Shift assigned successfully", assignment));
    }

    @DeleteMapping("/assignments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> cancelAssignment(@PathVariable String id) {
        rosterService.cancelShiftAssignment(id);
        return ResponseEntity.ok(ApiResponse.success("Shift assignment cancelled", null));
    }

    @GetMapping("/assignments/period/{rosterPeriodId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<List<ShiftAssignment>>> getAssignmentsByPeriod(
            @PathVariable String rosterPeriodId) {
        List<ShiftAssignment> assignments = rosterService.getAssignmentsByPeriod(rosterPeriodId);
        return ResponseEntity.ok(ApiResponse.success("Period shift assignments retrieved", assignments));
    }

    @GetMapping("/assignments/staff/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<List<ShiftAssignment>>> getStaffShifts(
            @PathVariable String userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<ShiftAssignment> shifts = rosterService.getStaffShifts(userId, start, end);
        return ResponseEntity.ok(ApiResponse.success("Staff shifts retrieved", shifts));
    }
}

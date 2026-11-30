package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.dto.rostering.CreateLeaveRequest;
import com.hospital.backend.dto.rostering.CreateStaffProfileRequest;
import com.hospital.backend.enums.LeaveStatus;
import com.hospital.backend.model.LeaveRequest;
import com.hospital.backend.model.StaffAvailability;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.model.User;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.StaffSchedulingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/rostering")
@RequiredArgsConstructor
public class StaffRosteringController {

    private final StaffSchedulingService schedulingService;
    private final AuthorizationService authz;

    @PostMapping("/staff/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<StaffProfile>> createOrUpdateProfile(
            @Valid @RequestBody CreateStaffProfileRequest request) {
        StaffProfile profile = schedulingService.createOrUpdateStaffProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Staff profile saved successfully", profile));
    }

    @GetMapping("/staff/profile/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<StaffProfile>> getMyProfile() {
        User user = authz.getCurrentUser();
        StaffProfile profile = schedulingService.getStaffProfileByUserId(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Staff profile retrieved", profile));
    }

    @GetMapping("/staff/profile/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<StaffProfile>> getProfileByUserId(@PathVariable String userId) {
        StaffProfile profile = schedulingService.getStaffProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Staff profile retrieved", profile));
    }

    @GetMapping("/staff/department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<Page<StaffProfile>>> getProfilesByDepartment(
            @PathVariable String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<StaffProfile> profiles = schedulingService.getStaffProfilesByDepartment(department, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Department staff profiles retrieved", profiles));
    }

    @PutMapping("/staff/availability")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<StaffAvailability>> updateAvailability(
            @RequestBody StaffAvailability availability) {
        User user = authz.getCurrentUser();
        StaffAvailability updated = schedulingService.updateStaffAvailability(user.getId(), availability);
        return ResponseEntity.ok(ApiResponse.success("Staff availability updated", updated));
    }

    @GetMapping("/staff/availability/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<StaffAvailability>> getMyAvailability() {
        User user = authz.getCurrentUser();
        StaffAvailability avail = schedulingService.getStaffAvailability(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Staff availability retrieved", avail));
    }

    @PostMapping("/leaves")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<LeaveRequest>> requestLeave(
            @Valid @RequestBody CreateLeaveRequest request) {
        User user = authz.getCurrentUser();
        LeaveRequest leave = schedulingService.requestLeave(user.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Leave requested successfully", leave));
    }

    @PutMapping("/leaves/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<LeaveRequest>> approveLeave(@PathVariable String id) {
        User user = authz.getCurrentUser();
        LeaveRequest approved = schedulingService.approveLeave(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Leave approved", approved));
    }

    @PutMapping("/leaves/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<LeaveRequest>> rejectLeave(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        User user = authz.getCurrentUser();
        String reason = body.getOrDefault("reason", "Administrative decision");
        LeaveRequest rejected = schedulingService.rejectLeave(id, user.getId(), reason);
        return ResponseEntity.ok(ApiResponse.success("Leave rejected", rejected));
    }

    @PutMapping("/leaves/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<LeaveRequest>> cancelLeave(@PathVariable String id) {
        User user = authz.getCurrentUser();
        LeaveRequest cancelled = schedulingService.cancelLeave(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Leave cancelled", cancelled));
    }

    @GetMapping("/leaves/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<LeaveRequest>>> getMyLeaves(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User user = authz.getCurrentUser();
        Page<LeaveRequest> leaves = schedulingService.getLeaveRequestsByUser(user.getId(), PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("My leaves retrieved", leaves));
    }

    @GetMapping("/leaves/department/{department}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<Page<LeaveRequest>>> getDepartmentLeaves(
            @PathVariable String department,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<LeaveRequest> leaves = schedulingService.getLeaveRequestsByDepartment(department, status, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Department leaves retrieved", leaves));
    }
}

package com.hospital.backend.service.impl;

import com.hospital.backend.dto.rostering.CreateLeaveRequest;
import com.hospital.backend.dto.rostering.CreateStaffProfileRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LeaveStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LeaveRequest;
import com.hospital.backend.model.StaffAvailability;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.LeaveRequestRepository;
import com.hospital.backend.repository.StaffAvailabilityRepository;
import com.hospital.backend.repository.StaffProfileRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.StaffSchedulingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StaffSchedulingServiceImpl implements StaffSchedulingService {

    private final StaffProfileRepository staffProfileRepository;
    private final StaffAvailabilityRepository staffAvailabilityRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final UserRepository userRepository;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public StaffProfile createOrUpdateStaffProfile(CreateStaffProfileRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

        StaffProfile profile = staffProfileRepository.findByUserId(request.getUserId())
                .orElse(StaffProfile.builder().userId(request.getUserId()).createdAt(Instant.now()).build());

        profile.setEmployeeCode(request.getEmployeeCode());
        profile.setFullName(user.getFullName());
        profile.setEmail(user.getEmail());
        profile.setPhone(user.getPhoneNumber());
        profile.setRole(request.getRole());
        profile.setDepartment(request.getDepartment());
        if (request.getContractualHoursPerWeek() != null) {
            profile.setContractualHoursPerWeek(request.getContractualHoursPerWeek());
        }
        if (request.getPrimarySkills() != null) {
            profile.setPrimarySkills(request.getPrimarySkills());
        }
        if (request.getCertifications() != null) {
            profile.setCertifications(request.getCertifications());
        }
        profile.setUpdatedAt(Instant.now());

        StaffProfile saved = staffProfileRepository.save(profile);
        auditService.audit(null, "STAFF_PROFILE", saved.getId(),
                ClinicalAuditAction.STAFF_PROFILE_CONFIGURED, "SUCCESS", null,
                "Staff profile configured for: " + profile.getFullName());
        return saved;
    }

    @Override
    public StaffProfile getStaffProfileByUserId(String userId) {
        return staffProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found for user: " + userId));
    }

    @Override
    public Page<StaffProfile> getStaffProfilesByDepartment(String department, Pageable pageable) {
        return staffProfileRepository.findByDepartment(department, pageable);
    }

    @Override
    @Transactional
    public StaffAvailability updateStaffAvailability(String userId, StaffAvailability availability) {
        StaffAvailability existing = staffAvailabilityRepository.findByUserId(userId)
                .orElse(StaffAvailability.builder().userId(userId).createdAt(Instant.now()).build());

        if (availability.getTimezone() != null) {
            existing.setTimezone(availability.getTimezone());
        }
        if (availability.getRecurringSlots() != null) {
            existing.setRecurringSlots(availability.getRecurringSlots());
        }
        if (availability.getBlackoutDates() != null) {
            existing.setBlackoutDates(availability.getBlackoutDates());
        }
        existing.setUpdatedAt(Instant.now());

        return staffAvailabilityRepository.save(existing);
    }

    @Override
    public StaffAvailability getStaffAvailability(String userId) {
        return staffAvailabilityRepository.findByUserId(userId)
                .orElse(StaffAvailability.builder()
                        .userId(userId)
                        .timezone("Asia/Colombo")
                        .build());
    }

    @Override
    @Transactional
    public LeaveRequest requestLeave(String userId, CreateLeaveRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("Leave end date cannot be before start date");
        }

        StaffProfile profile = staffProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found for user: " + userId));

        // Check for overlapping leave requests
        List<LeaveRequest> overlapping = leaveRequestRepository.findOverlappingLeave(
                userId, request.getStartDate(), request.getEndDate());
        if (!overlapping.isEmpty()) {
            throw new IllegalStateException("An overlapping leave request already exists for the requested period");
        }

        LeaveRequest leaveRequest = LeaveRequest.builder()
                .userId(userId)
                .employeeCode(profile.getEmployeeCode())
                .staffName(profile.getFullName())
                .department(profile.getDepartment())
                .leaveType(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(LeaveStatus.REQUESTED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        auditService.audit(null, "LEAVE_REQUEST", saved.getId(),
                ClinicalAuditAction.LEAVE_REQUESTED, "SUCCESS", null,
                "Leave requested from " + request.getStartDate() + " to " + request.getEndDate());
        return saved;
    }

    @Override
    @Transactional
    public LeaveRequest approveLeave(String leaveRequestId, String managerUserId) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + leaveRequestId));

        if (leave.getStatus() != LeaveStatus.REQUESTED) {
            throw new IllegalStateException("Only REQUESTED leaves can be approved. Current status: " + leave.getStatus());
        }

        User manager = userRepository.findById(managerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager user not found: " + managerUserId));

        leave.setStatus(LeaveStatus.APPROVED);
        leave.setApprovedByUserId(managerUserId);
        leave.setApprovedByName(manager.getFullName());
        leave.setApprovedAt(Instant.now());
        leave.setUpdatedAt(Instant.now());

        LeaveRequest saved = leaveRequestRepository.save(leave);
        auditService.audit(null, "LEAVE_REQUEST", saved.getId(),
                ClinicalAuditAction.LEAVE_APPROVED, "SUCCESS", null,
                "Leave approved by manager: " + manager.getFullName());
        return saved;
    }

    @Override
    @Transactional
    public LeaveRequest rejectLeave(String leaveRequestId, String managerUserId, String reason) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + leaveRequestId));

        if (leave.getStatus() != LeaveStatus.REQUESTED) {
            throw new IllegalStateException("Only REQUESTED leaves can be rejected. Current status: " + leave.getStatus());
        }

        leave.setStatus(LeaveStatus.REJECTED);
        leave.setRejectionReason(reason);
        leave.setUpdatedAt(Instant.now());

        LeaveRequest saved = leaveRequestRepository.save(leave);
        auditService.audit(null, "LEAVE_REQUEST", saved.getId(),
                ClinicalAuditAction.LEAVE_REJECTED, "SUCCESS", null,
                "Leave rejected by manager. Reason: " + reason);
        return saved;
    }

    @Override
    @Transactional
    public LeaveRequest cancelLeave(String leaveRequestId, String userId) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + leaveRequestId));

        if (!leave.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Cannot cancel leave request belonging to another user");
        }
        if (leave.getStatus() == LeaveStatus.CANCELLED || leave.getStatus() == LeaveStatus.REJECTED) {
            throw new IllegalStateException("Leave request is already " + leave.getStatus());
        }

        leave.setStatus(LeaveStatus.CANCELLED);
        leave.setUpdatedAt(Instant.now());

        LeaveRequest saved = leaveRequestRepository.save(leave);
        auditService.audit(null, "LEAVE_REQUEST", saved.getId(),
                ClinicalAuditAction.LEAVE_CANCELLED, "SUCCESS", null,
                "Leave request cancelled by employee");
        return saved;
    }

    @Override
    public Page<LeaveRequest> getLeaveRequestsByUser(String userId, Pageable pageable) {
        return leaveRequestRepository.findByUserId(userId, pageable);
    }

    @Override
    public Page<LeaveRequest> getLeaveRequestsByDepartment(String department, LeaveStatus status, Pageable pageable) {
        if (status != null) {
            return leaveRequestRepository.findByDepartmentAndStatus(department, status, pageable);
        }
        return leaveRequestRepository.findByDepartment(department, pageable);
    }
}

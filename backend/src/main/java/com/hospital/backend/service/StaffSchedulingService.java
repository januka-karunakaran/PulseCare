package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.CreateLeaveRequest;
import com.hospital.backend.dto.rostering.CreateStaffProfileRequest;
import com.hospital.backend.enums.LeaveStatus;
import com.hospital.backend.model.LeaveRequest;
import com.hospital.backend.model.StaffAvailability;
import com.hospital.backend.model.StaffProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StaffSchedulingService {

    StaffProfile createOrUpdateStaffProfile(CreateStaffProfileRequest request);

    StaffProfile getStaffProfileByUserId(String userId);

    Page<StaffProfile> getStaffProfilesByDepartment(String department, Pageable pageable);

    StaffAvailability updateStaffAvailability(String userId, StaffAvailability availability);

    StaffAvailability getStaffAvailability(String userId);

    LeaveRequest requestLeave(String userId, CreateLeaveRequest request);

    LeaveRequest approveLeave(String leaveRequestId, String managerUserId);

    LeaveRequest rejectLeave(String leaveRequestId, String managerUserId, String reason);

    LeaveRequest cancelLeave(String leaveRequestId, String userId);

    Page<LeaveRequest> getLeaveRequestsByUser(String userId, Pageable pageable);

    Page<LeaveRequest> getLeaveRequestsByDepartment(String department, LeaveStatus status, Pageable pageable);
}

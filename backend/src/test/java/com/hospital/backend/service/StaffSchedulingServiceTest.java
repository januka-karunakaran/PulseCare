package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.CreateLeaveRequest;
import com.hospital.backend.dto.rostering.CreateStaffProfileRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LeaveStatus;
import com.hospital.backend.enums.LeaveType;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.LeaveRequest;
import com.hospital.backend.model.StaffAvailability;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.LeaveRequestRepository;
import com.hospital.backend.repository.StaffAvailabilityRepository;
import com.hospital.backend.repository.StaffProfileRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.impl.StaffSchedulingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffSchedulingServiceTest {

    @Mock
    private StaffProfileRepository staffProfileRepository;

    @Mock
    private StaffAvailabilityRepository staffAvailabilityRepository;

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private StaffSchedulingServiceImpl schedulingService;

    private User staffUser;
    private User managerUser;
    private StaffProfile staffProfile;

    @BeforeEach
    void setUp() {
        staffUser = User.builder()
                .id("user-nurse-1")
                .fullName("Nurse Sarah Jenkins")
                .email("sarah.j@pulsecare.com")
                .phoneNumber("+94771234567")
                .role(Role.DOCTOR)
                .build();

        managerUser = User.builder()
                .id("user-admin-1")
                .fullName("Director Silva")
                .role(Role.ADMIN)
                .build();

        staffProfile = StaffProfile.builder()
                .id("prof-1")
                .userId("user-nurse-1")
                .employeeCode("EMP-N-101")
                .fullName("Nurse Sarah Jenkins")
                .role(StaffRole.NURSE)
                .department("ICU")
                .contractualHoursPerWeek(40.0)
                .build();
    }

    @Test
    @DisplayName("Should create or update staff profile with audit logging")
    void testCreateStaffProfile() {
        when(userRepository.findById("user-nurse-1")).thenReturn(Optional.of(staffUser));
        when(staffProfileRepository.findByUserId("user-nurse-1")).thenReturn(Optional.empty());
        when(staffProfileRepository.save(any(StaffProfile.class))).thenAnswer(i -> {
            StaffProfile p = i.getArgument(0);
            p.setId("prof-1");
            return p;
        });

        CreateStaffProfileRequest req = CreateStaffProfileRequest.builder()
                .userId("user-nurse-1")
                .employeeCode("EMP-N-101")
                .role(StaffRole.NURSE)
                .department("ICU")
                .contractualHoursPerWeek(36.0)
                .build();

        StaffProfile created = schedulingService.createOrUpdateStaffProfile(req);

        assertThat(created).isNotNull();
        assertThat(created.getEmployeeCode()).isEqualTo("EMP-N-101");
        assertThat(created.getFullName()).isEqualTo("Nurse Sarah Jenkins");
        assertThat(created.getContractualHoursPerWeek()).isEqualTo(36.0);
        verify(auditService).audit(eq(null), eq("STAFF_PROFILE"), eq("prof-1"), eq(ClinicalAuditAction.STAFF_PROFILE_CONFIGURED), eq("SUCCESS"), eq(null), any());
    }

    @Test
    @DisplayName("Should submit leave request when no overlap exists")
    void testRequestLeaveSuccess() {
        when(staffProfileRepository.findByUserId("user-nurse-1")).thenReturn(Optional.of(staffProfile));
        when(leaveRequestRepository.findOverlappingLeave(eq("user-nurse-1"), any(), any()))
                .thenReturn(Collections.emptyList());
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(i -> {
            LeaveRequest r = i.getArgument(0);
            r.setId("leave-1");
            return r;
        });

        CreateLeaveRequest req = CreateLeaveRequest.builder()
                .leaveType(LeaveType.ANNUAL)
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusDays(15))
                .reason("Annual family vacation")
                .build();

        LeaveRequest leave = schedulingService.requestLeave("user-nurse-1", req);

        assertThat(leave).isNotNull();
        assertThat(leave.getStatus()).isEqualTo(LeaveStatus.REQUESTED);
        assertThat(leave.getStaffName()).isEqualTo("Nurse Sarah Jenkins");
        assertThat(leave.getDepartment()).isEqualTo("ICU");
        verify(auditService).audit(eq(null), eq("LEAVE_REQUEST"), eq("leave-1"), eq(ClinicalAuditAction.LEAVE_REQUESTED), eq("SUCCESS"), eq(null), any());
    }

    @Test
    @DisplayName("Should reject leave request when overlapping approved/requested leave exists")
    void testRequestLeaveOverlapConflict() {
        when(staffProfileRepository.findByUserId("user-nurse-1")).thenReturn(Optional.of(staffProfile));
        LeaveRequest existing = LeaveRequest.builder()
                .id("leave-old")
                .status(LeaveStatus.APPROVED)
                .startDate(LocalDate.now().plusDays(8))
                .endDate(LocalDate.now().plusDays(12))
                .build();
        when(leaveRequestRepository.findOverlappingLeave(eq("user-nurse-1"), any(), any()))
                .thenReturn(Collections.singletonList(existing));

        CreateLeaveRequest req = CreateLeaveRequest.builder()
                .leaveType(LeaveType.ANNUAL)
                .startDate(LocalDate.now().plusDays(10))
                .endDate(LocalDate.now().plusDays(15))
                .reason("Conflict period")
                .build();

        assertThatThrownBy(() -> schedulingService.requestLeave("user-nurse-1", req))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("overlapping leave request already exists");
    }

    @Test
    @DisplayName("Should approve leave request by manager")
    void testApproveLeave() {
        LeaveRequest req = LeaveRequest.builder()
                .id("leave-1")
                .userId("user-nurse-1")
                .status(LeaveStatus.REQUESTED)
                .build();

        when(leaveRequestRepository.findById("leave-1")).thenReturn(Optional.of(req));
        when(userRepository.findById("user-admin-1")).thenReturn(Optional.of(managerUser));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(i -> i.getArgument(0));

        LeaveRequest approved = schedulingService.approveLeave("leave-1", "user-admin-1");

        assertThat(approved.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(approved.getApprovedByUserId()).isEqualTo("user-admin-1");
        assertThat(approved.getApprovedByName()).isEqualTo("Director Silva");
        verify(auditService).audit(eq(null), eq("LEAVE_REQUEST"), eq("leave-1"), eq(ClinicalAuditAction.LEAVE_APPROVED), eq("SUCCESS"), eq(null), any());
    }
}

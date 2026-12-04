package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.CreateShiftSwapRequest;
import com.hospital.backend.dto.rostering.ShiftConflictResult;
import com.hospital.backend.enums.RosterPeriodStatus;
import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.enums.ShiftSwapStatus;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.RosterPeriod;
import com.hospital.backend.model.ShiftAssignment;
import com.hospital.backend.model.ShiftSwapRequest;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.RosterPeriodRepository;
import com.hospital.backend.repository.ShiftAssignmentRepository;
import com.hospital.backend.repository.ShiftSwapRequestRepository;
import com.hospital.backend.repository.StaffProfileRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.impl.ShiftSwapWorkflowServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShiftSwapWorkflowServiceTest {

    @Mock
    private RosterPeriodRepository periodRepository;

    @Mock
    private ShiftAssignmentRepository assignmentRepository;

    @Mock
    private ShiftSwapRequestRepository swapRepository;

    @Mock
    private StaffProfileRepository profileRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ShiftRosterService rosterService;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private ShiftSwapWorkflowServiceImpl swapService;

    private ShiftAssignment shiftA;
    private ShiftAssignment shiftB;
    private StaffProfile nurseA;
    private StaffProfile nurseB;
    private User manager;

    @BeforeEach
    void setUp() {
        shiftA = ShiftAssignment.builder()
                .id("shift-a")
                .rosterPeriodId("period-1")
                .userId("nurse-1")
                .employeeCode("EMP-N1")
                .staffName("Nurse Alice")
                .role(StaffRole.NURSE)
                .status(ShiftAssignmentStatus.SCHEDULED)
                .date(LocalDate.of(2026, 11, 20))
                .startDateTime(Instant.parse("2026-11-20T01:30:00Z"))
                .endDateTime(Instant.parse("2026-11-20T09:30:00Z"))
                .build();

        shiftB = ShiftAssignment.builder()
                .id("shift-b")
                .rosterPeriodId("period-1")
                .userId("nurse-2")
                .employeeCode("EMP-N2")
                .staffName("Nurse Bob")
                .role(StaffRole.NURSE)
                .status(ShiftAssignmentStatus.SCHEDULED)
                .date(LocalDate.of(2026, 11, 22))
                .startDateTime(Instant.parse("2026-11-22T01:30:00Z"))
                .endDateTime(Instant.parse("2026-11-22T09:30:00Z"))
                .build();

        nurseA = StaffProfile.builder()
                .userId("nurse-1")
                .fullName("Nurse Alice")
                .role(StaffRole.NURSE)
                .build();

        nurseB = StaffProfile.builder()
                .userId("nurse-2")
                .fullName("Nurse Bob")
                .role(StaffRole.NURSE)
                .build();

        manager = User.builder()
                .id("mgr-1")
                .fullName("Charge Nurse Clara")
                .build();
    }

    @Test
    @DisplayName("Should initiate peer shift swap successfully")
    void testInitiateSwapRequest() {
        when(assignmentRepository.findById("shift-a")).thenReturn(Optional.of(shiftA));
        when(assignmentRepository.findById("shift-b")).thenReturn(Optional.of(shiftB));
        when(profileRepository.findByUserId("nurse-1")).thenReturn(Optional.of(nurseA));
        when(profileRepository.findByUserId("nurse-2")).thenReturn(Optional.of(nurseB));
        when(swapRepository.save(any(ShiftSwapRequest.class))).thenAnswer(i -> {
            ShiftSwapRequest r = i.getArgument(0);
            r.setId("swap-1");
            return r;
        });

        CreateShiftSwapRequest req = CreateShiftSwapRequest.builder()
                .requestorShiftId("shift-a")
                .targetShiftId("shift-b")
                .reason("Need Sunday off for family wedding")
                .build();

        ShiftSwapRequest result = swapService.initiateSwapRequest("nurse-1", req);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(ShiftSwapStatus.REQUESTED);
        assertThat(result.getRequestorName()).isEqualTo("Nurse Alice");
        assertThat(result.getTargetName()).isEqualTo("Nurse Bob");
    }

    @Test
    @DisplayName("Should approve and reciprocally execute shift swap by manager")
    void testManagerApproveSwap() {
        ShiftSwapRequest swap = ShiftSwapRequest.builder()
                .id("swap-1")
                .requestorShiftId("shift-a")
                .requestorUserId("nurse-1")
                .targetShiftId("shift-b")
                .targetUserId("nurse-2")
                .status(ShiftSwapStatus.PEER_ACCEPTED)
                .build();

        when(swapRepository.findById("swap-1")).thenReturn(Optional.of(swap));
        when(userRepository.findById("mgr-1")).thenReturn(Optional.of(manager));
        when(assignmentRepository.findById("shift-a")).thenReturn(Optional.of(shiftA));
        when(assignmentRepository.findById("shift-b")).thenReturn(Optional.of(shiftB));
        when(rosterService.validateShiftConflicts(eq("nurse-1"), any(), any(), any())).thenReturn(new ShiftConflictResult());
        when(rosterService.validateShiftConflicts(eq("nurse-2"), any(), any(), any())).thenReturn(new ShiftConflictResult());
        when(swapRepository.save(any(ShiftSwapRequest.class))).thenAnswer(i -> i.getArgument(0));

        ShiftSwapRequest approved = swapService.managerApproveSwap("swap-1", "mgr-1");

        assertThat(approved.getStatus()).isEqualTo(ShiftSwapStatus.MANAGER_APPROVED);
        assertThat(approved.getManagerName()).isEqualTo("Charge Nurse Clara");

        // Verify reciprocal swap in assignments
        assertThat(shiftA.getUserId()).isEqualTo("nurse-2");
        assertThat(shiftA.getStaffName()).isEqualTo("Nurse Bob");

        assertThat(shiftB.getUserId()).isEqualTo("nurse-1");
        assertThat(shiftB.getStaffName()).isEqualTo("Nurse Alice");
    }
}

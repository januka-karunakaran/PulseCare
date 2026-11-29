package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.AssignShiftRequest;
import com.hospital.backend.dto.rostering.ShiftConflictResult;
import com.hospital.backend.enums.LeaveType;
import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.enums.ShiftType;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.LeaveRequest;
import com.hospital.backend.model.RosterPeriod;
import com.hospital.backend.model.ShiftAssignment;
import com.hospital.backend.model.ShiftTemplate;
import com.hospital.backend.model.StaffAvailability;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.repository.LeaveRequestRepository;
import com.hospital.backend.repository.RosterPeriodRepository;
import com.hospital.backend.repository.ShiftAssignmentRepository;
import com.hospital.backend.repository.ShiftTemplateRepository;
import com.hospital.backend.repository.StaffAvailabilityRepository;
import com.hospital.backend.repository.StaffProfileRepository;
import com.hospital.backend.service.impl.ShiftRosterServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShiftRosterServiceTest {

    @Mock
    private ShiftTemplateRepository templateRepository;

    @Mock
    private RosterPeriodRepository periodRepository;

    @Mock
    private ShiftAssignmentRepository assignmentRepository;

    @Mock
    private StaffProfileRepository profileRepository;

    @Mock
    private StaffAvailabilityRepository availabilityRepository;

    @Mock
    private LeaveRequestRepository leaveRepository;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private ShiftRosterServiceImpl rosterService;

    private ShiftTemplate morningTemplate;
    private RosterPeriod period;
    private StaffProfile staffProfile;

    @BeforeEach
    void setUp() {
        morningTemplate = ShiftTemplate.builder()
                .id("tpl-morning")
                .templateCode("ICU-MORN")
                .name("ICU Morning Shift")
                .department("ICU")
                .shiftType(ShiftType.MORNING)
                .startTime(LocalTime.of(7, 0))
                .endTime(LocalTime.of(15, 0))
                .durationHours(8.0)
                .requiredRole(StaffRole.NURSE)
                .build();

        period = RosterPeriod.builder()
                .id("period-nov")
                .department("ICU")
                .startDate(LocalDate.of(2026, 11, 1))
                .endDate(LocalDate.of(2026, 11, 30))
                .build();

        staffProfile = StaffProfile.builder()
                .id("prof-1")
                .userId("user-nurse-1")
                .employeeCode("EMP-N-101")
                .fullName("Nurse Sarah")
                .role(StaffRole.NURSE)
                .department("ICU")
                .build();
    }

    @Test
    @DisplayName("Should detect conflict if staff has approved leave on shift date")
    void testValidateShiftConflictLeave() {
        LocalDate date = LocalDate.of(2026, 11, 15);
        LeaveRequest leave = LeaveRequest.builder()
                .leaveType(LeaveType.ANNUAL)
                .startDate(date)
                .endDate(date.plusDays(5))
                .build();

        when(leaveRepository.findOverlappingLeave("user-nurse-1", date, date))
                .thenReturn(Collections.singletonList(leave));

        ShiftConflictResult result = rosterService.validateShiftConflicts(
                "user-nurse-1", date, Instant.now(), Instant.now().plus(8, ChronoUnit.HOURS));

        assertThat(result.isHasConflict()).isTrue();
        assertThat(result.getConflictReasons().get(0)).contains("Staff is on ANNUAL leave");
    }

    @Test
    @DisplayName("Should detect conflict if staff is scheduled without mandatory 11-hour rest")
    void testValidateShiftConflictInsufficientRest() {
        LocalDate date = LocalDate.of(2026, 11, 15);
        Instant nextShiftStart = Instant.parse("2026-11-15T01:30:00Z"); // 07:00 Asia/Colombo
        Instant nextShiftEnd = Instant.parse("2026-11-15T09:30:00Z");   // 15:00 Asia/Colombo

        // Previous shift ended at 23:00 Asia/Colombo (17:30 UTC), leaving only 8 hours rest
        Instant prevShiftEnd = Instant.parse("2026-11-14T17:30:00Z");
        ShiftAssignment previousShift = ShiftAssignment.builder()
                .templateCode("ICU-NIGHT")
                .startDateTime(Instant.parse("2026-11-14T09:30:00Z"))
                .endDateTime(prevShiftEnd)
                .build();

        when(leaveRepository.findOverlappingLeave("user-nurse-1", date, date)).thenReturn(Collections.emptyList());
        when(availabilityRepository.findByUserId("user-nurse-1")).thenReturn(Optional.empty());
        when(assignmentRepository.findOverlappingShifts(eq("user-nurse-1"), any(), any())).thenReturn(Collections.emptyList());
        when(assignmentRepository.findShiftsWithinInterval(eq("user-nurse-1"), any(), any()))
                .thenReturn(Collections.singletonList(previousShift));

        ShiftConflictResult result = rosterService.validateShiftConflicts("user-nurse-1", date, nextShiftStart, nextShiftEnd);

        assertThat(result.isHasConflict()).isTrue();
        assertThat(result.getConflictReasons().get(0)).contains("Insufficient rest time");
    }

    @Test
    @DisplayName("Should assign shift successfully when no conflict occurs")
    void testAssignShiftSuccess() {
        LocalDate date = LocalDate.of(2026, 11, 15);
        AssignShiftRequest req = AssignShiftRequest.builder()
                .rosterPeriodId("period-nov")
                .shiftTemplateId("tpl-morning")
                .userId("user-nurse-1")
                .date(date)
                .build();

        when(periodRepository.findById("period-nov")).thenReturn(Optional.of(period));
        when(templateRepository.findById("tpl-morning")).thenReturn(Optional.of(morningTemplate));
        when(profileRepository.findByUserId("user-nurse-1")).thenReturn(Optional.of(staffProfile));
        when(leaveRepository.findOverlappingLeave("user-nurse-1", date, date)).thenReturn(Collections.emptyList());
        when(availabilityRepository.findByUserId("user-nurse-1")).thenReturn(Optional.empty());
        when(assignmentRepository.findOverlappingShifts(eq("user-nurse-1"), any(), any())).thenReturn(Collections.emptyList());
        when(assignmentRepository.findShiftsWithinInterval(eq("user-nurse-1"), any(), any())).thenReturn(Collections.emptyList());
        when(assignmentRepository.save(any(ShiftAssignment.class))).thenAnswer(i -> {
            ShiftAssignment a = i.getArgument(0);
            a.setId("assign-1");
            return a;
        });

        ShiftAssignment assigned = rosterService.assignShift(req);

        assertThat(assigned).isNotNull();
        assertThat(assigned.getTemplateCode()).isEqualTo("ICU-MORN");
        assertThat(assigned.getStatus()).isEqualTo(ShiftAssignmentStatus.SCHEDULED);
        assertThat(assigned.getStaffName()).isEqualTo("Nurse Sarah");
    }
}

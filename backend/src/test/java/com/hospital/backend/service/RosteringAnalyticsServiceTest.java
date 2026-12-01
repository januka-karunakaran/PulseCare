package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.DepartmentCoverageReportDTO;
import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.enums.ShiftType;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.ShiftAssignment;
import com.hospital.backend.model.ShiftTemplate;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.repository.NotificationOutboxRepository;
import com.hospital.backend.repository.ShiftAssignmentRepository;
import com.hospital.backend.repository.ShiftTemplateRepository;
import com.hospital.backend.repository.StaffProfileRepository;
import com.hospital.backend.service.impl.RosteringAnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RosteringAnalyticsServiceTest {

    @Mock
    private ShiftAssignmentRepository assignmentRepository;

    @Mock
    private ShiftTemplateRepository templateRepository;

    @Mock
    private StaffProfileRepository profileRepository;

    @Mock
    private NotificationOutboxRepository outboxRepository;

    @InjectMocks
    private RosteringAnalyticsServiceImpl analyticsService;

    private ShiftTemplate template;
    private ShiftAssignment assignment1;
    private ShiftAssignment assignmentOnCall;

    @BeforeEach
    void setUp() {
        template = ShiftTemplate.builder()
                .id("tpl-1")
                .minimumStaffCount(2)
                .department("ICU")
                .build();

        LocalDate today = LocalDate.of(2026, 11, 25);

        assignment1 = ShiftAssignment.builder()
                .id("assign-1")
                .userId("nurse-1")
                .staffName("Nurse Alice")
                .role(StaffRole.NURSE)
                .department("ICU")
                .date(today)
                .shiftType(ShiftType.MORNING)
                .status(ShiftAssignmentStatus.SCHEDULED)
                .build();

        assignmentOnCall = ShiftAssignment.builder()
                .id("assign-2")
                .userId("doc-1")
                .staffName("Dr. Silva")
                .role(StaffRole.DOCTOR)
                .department("ICU")
                .date(today)
                .shiftType(ShiftType.ON_CALL)
                .status(ShiftAssignmentStatus.SCHEDULED)
                .build();
    }

    @Test
    @DisplayName("Should generate coverage report identifying understaffed slots and on-call roster")
    void testGenerateDepartmentCoverageReport() {
        LocalDate start = LocalDate.of(2026, 11, 25);
        LocalDate end = LocalDate.of(2026, 11, 26);

        when(assignmentRepository.findByDepartmentAndDateBetween("ICU", start, end))
                .thenReturn(Arrays.asList(assignment1, assignmentOnCall));
        when(templateRepository.findByDepartmentAndActive("ICU", true))
                .thenReturn(Collections.singletonList(template));
        when(profileRepository.findByUserId("doc-1")).thenReturn(Optional.of(
                StaffProfile.builder().userId("doc-1").phone("+94771112233").build()
        ));

        DepartmentCoverageReportDTO report = analyticsService.generateDepartmentCoverageReport("ICU", start, end);

        assertThat(report).isNotNull();
        assertThat(report.getDepartment()).isEqualTo("ICU");
        assertThat(report.getTotalScheduledShifts()).isEqualTo(2);
        assertThat(report.getDailyBreakdown()).hasSize(2);

        // Day 1 has 2 shifts (meets min staff 2) -> not understaffed
        assertThat(report.getDailyBreakdown().get(0).isUnderstaffed()).isFalse();
        // Day 2 has 0 shifts -> understaffed
        assertThat(report.getDailyBreakdown().get(1).isUnderstaffed()).isTrue();

        assertThat(report.getOnCallRoster()).hasSize(1);
        assertThat(report.getOnCallRoster().get(0).getStaffName()).isEqualTo("Dr. Silva");
        assertThat(report.getOnCallRoster().get(0).getContactPhone()).isEqualTo("+94771112233");
    }

    @Test
    @DisplayName("Should dispatch upcoming shift reminders to notification outbox with deduplication key")
    void testDispatchUpcomingShiftReminders() {
        LocalDate today = LocalDate.now();
        Instant shiftStart = Instant.now().plusSeconds(3600); // in 1 hour

        ShiftAssignment upcomingShift = ShiftAssignment.builder()
                .id("shift-upcoming")
                .userId("nurse-1")
                .templateCode("ICU-MORN")
                .department("ICU")
                .role(StaffRole.NURSE)
                .date(today)
                .startDateTime(shiftStart)
                .status(ShiftAssignmentStatus.SCHEDULED)
                .build();

        when(assignmentRepository.findByUserIdAndDateBetween(eq(null), any(), any()))
                .thenReturn(Collections.singletonList(upcomingShift));
        when(outboxRepository.findByDeduplicationKey(any())).thenReturn(Optional.empty());
        when(profileRepository.findByUserId("nurse-1")).thenReturn(Optional.of(
                StaffProfile.builder().userId("nurse-1").email("nurse@pulsecare.com").build()
        ));

        int queued = analyticsService.dispatchUpcomingShiftReminders(24);

        assertThat(queued).isEqualTo(1);
        verify(outboxRepository).save(any());
    }
}

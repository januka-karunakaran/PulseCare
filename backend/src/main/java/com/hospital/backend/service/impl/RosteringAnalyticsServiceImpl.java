package com.hospital.backend.service.impl;

import com.hospital.backend.dto.rostering.DepartmentCoverageReportDTO;
import com.hospital.backend.enums.OutboxChannel;
import com.hospital.backend.enums.OutboxStatus;
import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.enums.ShiftType;
import com.hospital.backend.model.NotificationOutbox;
import com.hospital.backend.model.ShiftAssignment;
import com.hospital.backend.model.ShiftTemplate;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.repository.NotificationOutboxRepository;
import com.hospital.backend.repository.ShiftAssignmentRepository;
import com.hospital.backend.repository.ShiftTemplateRepository;
import com.hospital.backend.repository.StaffProfileRepository;
import com.hospital.backend.service.RosteringAnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RosteringAnalyticsServiceImpl implements RosteringAnalyticsService {

    private final ShiftAssignmentRepository assignmentRepository;
    private final ShiftTemplateRepository templateRepository;
    private final StaffProfileRepository profileRepository;
    private final NotificationOutboxRepository outboxRepository;

    @Override
    public DepartmentCoverageReportDTO generateDepartmentCoverageReport(
            String department, LocalDate startDate, LocalDate endDate) {

        List<ShiftAssignment> assignments = assignmentRepository.findByDepartmentAndDateBetween(
                department, startDate, endDate);

        List<ShiftTemplate> templates = templateRepository.findByDepartmentAndActive(department, true);
        int dailyRequiredHeadcount = templates.stream()
                .mapToInt(t -> t.getMinimumStaffCount() != null ? t.getMinimumStaffCount() : 1)
                .sum();
        if (dailyRequiredHeadcount == 0) {
            dailyRequiredHeadcount = 2; // Default minimum baseline
        }

        Map<LocalDate, List<ShiftAssignment>> shiftsByDate = assignments.stream()
                .filter(a -> a.getStatus() == ShiftAssignmentStatus.SCHEDULED || a.getStatus() == ShiftAssignmentStatus.COMPLETED)
                .collect(Collectors.groupingBy(ShiftAssignment::getDate));

        List<DepartmentCoverageReportDTO.DailyCoverageDTO> dailyList = new ArrayList<>();
        int understaffedDays = 0;
        int totalDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;

        for (LocalDate cur = startDate; !cur.isAfter(endDate); cur = cur.plusDays(1)) {
            List<ShiftAssignment> dayShifts = shiftsByDate.getOrDefault(cur, new ArrayList<>());
            int actualCount = dayShifts.size();
            boolean understaffed = actualCount < dailyRequiredHeadcount;
            if (understaffed) {
                understaffedDays++;
            }

            dailyList.add(DepartmentCoverageReportDTO.DailyCoverageDTO.builder()
                    .date(cur)
                    .requiredHeadcount(dailyRequiredHeadcount)
                    .actualScheduledHeadcount(actualCount)
                    .understaffed(understaffed)
                    .scheduledStaffNames(dayShifts.stream().map(ShiftAssignment::getStaffName).collect(Collectors.toList()))
                    .build());
        }

        // On-Call Roster extraction
        List<DepartmentCoverageReportDTO.OnCallStaffDTO> onCallList = assignments.stream()
                .filter(a -> a.getShiftType() == ShiftType.ON_CALL)
                .map(a -> {
                    StaffProfile prof = profileRepository.findByUserId(a.getUserId()).orElse(null);
                    return DepartmentCoverageReportDTO.OnCallStaffDTO.builder()
                            .staffName(a.getStaffName())
                            .employeeCode(a.getEmployeeCode())
                            .role(a.getRole() != null ? a.getRole().name() : "STAFF")
                            .date(a.getDate())
                            .contactPhone(prof != null ? prof.getPhone() : "N/A")
                            .build();
                })
                .collect(Collectors.toList());

        double coveragePercentage = totalDays > 0 ?
                Math.round(((double) (totalDays - understaffedDays) / (double) totalDays) * 1000.0) / 10.0 : 100.0;

        return DepartmentCoverageReportDTO.builder()
                .department(department)
                .startDate(startDate)
                .endDate(endDate)
                .totalScheduledShifts(assignments.size())
                .totalUnderstaffedSlots(understaffedDays)
                .overallCoveragePercentage(coveragePercentage)
                .dailyBreakdown(dailyList)
                .onCallRoster(onCallList)
                .build();
    }

    @Override
    @Transactional
    public int dispatchUpcomingShiftReminders(int lookaheadHours) {
        Instant now = Instant.now();
        Instant windowEnd = now.plus(lookaheadHours, ChronoUnit.HOURS);

        // Fetch scheduled shifts starting within the lookahead window
        LocalDate today = LocalDate.now();
        List<ShiftAssignment> upcoming = assignmentRepository.findByUserIdAndDateBetween(
                null, today, today.plusDays(2)); // broad range check fallback

        // Refine in memory based on exact UTC start time
        List<ShiftAssignment> targetShifts = upcoming.stream()
                .filter(a -> a.getStatus() == ShiftAssignmentStatus.SCHEDULED)
                .filter(a -> a.getStartDateTime() != null && a.getStartDateTime().isAfter(now) && !a.getStartDateTime().isAfter(windowEnd))
                .collect(Collectors.toList());

        int queuedCount = 0;
        for (ShiftAssignment shift : targetShifts) {
            String dedupKey = String.format("REMINDER_SHIFT_%s_%s", shift.getId(), shift.getStartDateTime().toEpochMilli());
            if (outboxRepository.findByDeduplicationKey(dedupKey).isPresent()) {
                continue;
            }

            StaffProfile profile = profileRepository.findByUserId(shift.getUserId()).orElse(null);
            String email = profile != null ? profile.getEmail() : null;

            Map<String, String> meta = new HashMap<>();
            meta.put("shiftId", shift.getId());
            meta.put("templateCode", shift.getTemplateCode());
            meta.put("department", shift.getDepartment());

            NotificationOutbox notification = NotificationOutbox.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("STAFF_SHIFT_REMINDER")
                    .aggregateId(shift.getId())
                    .recipientUserId(shift.getUserId())
                    .recipientEmail(email)
                    .recipientRole(shift.getRole() != null ? shift.getRole().name() : "STAFF")
                    .channel(OutboxChannel.IN_APP)
                    .payloadVersion(1)
                    .status(OutboxStatus.PENDING)
                    .attemptCount(0)
                    .maxAttempts(5)
                    .nextAttemptAt(now)
                    .createdAt(now)
                    .updatedAt(now)
                    .deduplicationKey(dedupKey)
                    .title("Upcoming Shift Reminder")
                    .message(String.format("You have a scheduled shift (%s) on %s at %s",
                            shift.getTemplateCode(), shift.getDate(), shift.getDepartment()))
                    .actionUrl("/staff/my-shifts")
                    .metadata(meta)
                    .build();

            outboxRepository.save(notification);
            queuedCount++;
        }

        return queuedCount;
    }
}

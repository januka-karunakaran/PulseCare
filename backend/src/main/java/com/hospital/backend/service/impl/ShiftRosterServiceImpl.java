package com.hospital.backend.service.impl;

import com.hospital.backend.dto.rostering.AssignShiftRequest;
import com.hospital.backend.dto.rostering.ShiftConflictResult;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.LeaveStatus;
import com.hospital.backend.enums.RosterPeriodStatus;
import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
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
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ShiftRosterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShiftRosterServiceImpl implements ShiftRosterService {

    private static final ZoneId HOSPITAL_ZONE = ZoneId.of("Asia/Colombo");
    private static final long MIN_REST_HOURS = 11; // Standard healthcare rest period

    private final ShiftTemplateRepository templateRepository;
    private final RosterPeriodRepository periodRepository;
    private final ShiftAssignmentRepository assignmentRepository;
    private final StaffProfileRepository profileRepository;
    private final StaffAvailabilityRepository availabilityRepository;
    private final LeaveRequestRepository leaveRepository;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public ShiftTemplate createShiftTemplate(ShiftTemplate template) {
        template.setCreatedAt(Instant.now());
        template.setUpdatedAt(Instant.now());
        return templateRepository.save(template);
    }

    @Override
    public List<ShiftTemplate> getShiftTemplatesByDepartment(String department) {
        return templateRepository.findByDepartmentAndActive(department, true);
    }

    @Override
    @Transactional
    public RosterPeriod createRosterPeriod(RosterPeriod period) {
        if (period.getEndDate().isBefore(period.getStartDate())) {
            throw new IllegalArgumentException("Roster period end date cannot be before start date");
        }
        period.setStatus(RosterPeriodStatus.DRAFT);
        period.setCreatedAt(Instant.now());
        period.setUpdatedAt(Instant.now());
        return periodRepository.save(period);
    }

    @Override
    public ShiftConflictResult validateShiftConflicts(String userId, LocalDate date, Instant startDateTime, Instant endDateTime) {
        ShiftConflictResult result = new ShiftConflictResult();

        // 1. Check Approved or Requested Leaves
        List<LeaveRequest> overlappingLeaves = leaveRepository.findOverlappingLeave(userId, date, date);
        if (!overlappingLeaves.isEmpty()) {
            LeaveRequest leave = overlappingLeaves.get(0);
            result.addConflict(String.format("Staff is on %s leave from %s to %s",
                    leave.getLeaveType(), leave.getStartDate(), leave.getEndDate()));
        }

        // 2. Check Blackout Dates and Unavailability
        availabilityRepository.findByUserId(userId).ifPresent(avail -> {
            if (avail.getBlackoutDates() != null && avail.getBlackoutDates().contains(date)) {
                result.addConflict(String.format("Date %s is registered as a blackout date for this staff member", date));
            }
            if (avail.getRecurringSlots() != null) {
                DayOfWeek dow = date.getDayOfWeek();
                for (StaffAvailability.AvailabilitySlot slot : avail.getRecurringSlots()) {
                    if (slot.getDayOfWeek() == dow && Boolean.FALSE.equals(slot.getAvailable())) {
                        result.addConflict(String.format("Staff is marked unavailable on %s recurring slots", dow));
                    }
                }
            }
        });

        // 3. Check Overlapping Shift Assignments
        List<ShiftAssignment> overlappingShifts = assignmentRepository.findOverlappingShifts(userId, startDateTime, endDateTime);
        if (!overlappingShifts.isEmpty()) {
            ShiftAssignment conflictShift = overlappingShifts.get(0);
            result.addConflict(String.format("Shift overlaps with existing assignment %s (%s to %s)",
                    conflictShift.getTemplateCode(), conflictShift.getStartDateTime(), conflictShift.getEndDateTime()));
        }

        // 4. Check Mandatory Minimum Rest Interval (11 hours between shifts)
        Instant restWindowStart = startDateTime.minus(MIN_REST_HOURS, ChronoUnit.HOURS);
        Instant restWindowEnd = endDateTime.plus(MIN_REST_HOURS, ChronoUnit.HOURS);
        List<ShiftAssignment> nearbyShifts = assignmentRepository.findShiftsWithinInterval(userId, restWindowStart, restWindowEnd);

        for (ShiftAssignment nearby : nearbyShifts) {
            if (nearby.getEndDateTime().isBefore(startDateTime)) {
                long restBetween = Duration.between(nearby.getEndDateTime(), startDateTime).toHours();
                if (restBetween < MIN_REST_HOURS) {
                    result.addConflict(String.format("Insufficient rest time: only %d hours rest after previous shift ending at %s (required: %d hrs)",
                            restBetween, nearby.getEndDateTime(), MIN_REST_HOURS));
                }
            }
            if (endDateTime.isBefore(nearby.getStartDateTime())) {
                long restBetween = Duration.between(endDateTime, nearby.getStartDateTime()).toHours();
                if (restBetween < MIN_REST_HOURS) {
                    result.addConflict(String.format("Insufficient rest time: only %d hours rest before next shift starting at %s (required: %d hrs)",
                            restBetween, nearby.getStartDateTime(), MIN_REST_HOURS));
                }
            }
        }

        return result;
    }

    @Override
    @Transactional
    public ShiftAssignment assignShift(AssignShiftRequest request) {
        RosterPeriod period = periodRepository.findById(request.getRosterPeriodId())
                .orElseThrow(() -> new ResourceNotFoundException("Roster period not found: " + request.getRosterPeriodId()));

        ShiftTemplate template = templateRepository.findById(request.getShiftTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("Shift template not found: " + request.getShiftTemplateId()));

        StaffProfile profile = profileRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff profile not found for user: " + request.getUserId()));

        // Calculate UTC start and end timestamps based on Asia/Colombo local time
        ZonedDateTime localStart = ZonedDateTime.of(request.getDate(), template.getStartTime(), HOSPITAL_ZONE);
        ZonedDateTime localEnd;
        if (template.getEndTime().isBefore(template.getStartTime()) || template.getEndTime().equals(template.getStartTime())) {
            // Overnight shift spans into next calendar day
            localEnd = ZonedDateTime.of(request.getDate().plusDays(1), template.getEndTime(), HOSPITAL_ZONE);
        } else {
            localEnd = ZonedDateTime.of(request.getDate(), template.getEndTime(), HOSPITAL_ZONE);
        }

        Instant startUtc = localStart.toInstant();
        Instant endUtc = localEnd.toInstant();

        // Validate conflicts through conflict engine
        ShiftConflictResult conflictResult = validateShiftConflicts(request.getUserId(), request.getDate(), startUtc, endUtc);
        if (conflictResult.isHasConflict()) {
            throw new IllegalStateException("Cannot assign shift due to conflict(s): " +
                    String.join("; ", conflictResult.getConflictReasons()));
        }

        ShiftAssignment assignment = ShiftAssignment.builder()
                .rosterPeriodId(period.getId())
                .shiftTemplateId(template.getId())
                .templateCode(template.getTemplateCode())
                .userId(profile.getUserId())
                .employeeCode(profile.getEmployeeCode())
                .staffName(profile.getFullName())
                .role(profile.getRole())
                .department(period.getDepartment())
                .date(request.getDate())
                .shiftType(template.getShiftType())
                .startDateTime(startUtc)
                .endDateTime(endUtc)
                .durationHours(template.getDurationHours())
                .status(ShiftAssignmentStatus.SCHEDULED)
                .notes(request.getNotes())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        ShiftAssignment saved = assignmentRepository.save(assignment);
        auditService.audit(null, "SHIFT_ASSIGNMENT", saved.getId(),
                ClinicalAuditAction.STAFF_PROFILE_CONFIGURED, "SUCCESS", null,
                String.format("Assigned shift %s on %s to %s", template.getTemplateCode(), request.getDate(), profile.getFullName()));
        return saved;
    }

    @Override
    @Transactional
    public void cancelShiftAssignment(String assignmentId) {
        ShiftAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift assignment not found: " + assignmentId));
        assignment.setStatus(ShiftAssignmentStatus.CANCELLED);
        assignment.setUpdatedAt(Instant.now());
        assignmentRepository.save(assignment);
    }

    @Override
    public List<ShiftAssignment> getAssignmentsByPeriod(String rosterPeriodId) {
        return assignmentRepository.findByRosterPeriodId(rosterPeriodId);
    }

    @Override
    public List<ShiftAssignment> getStaffShifts(String userId, LocalDate start, LocalDate end) {
        return assignmentRepository.findByUserIdAndDateBetween(userId, start, end);
    }
}

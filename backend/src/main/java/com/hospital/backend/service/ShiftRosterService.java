package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.AssignShiftRequest;
import com.hospital.backend.dto.rostering.ShiftConflictResult;
import com.hospital.backend.model.RosterPeriod;
import com.hospital.backend.model.ShiftAssignment;
import com.hospital.backend.model.ShiftTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public interface ShiftRosterService {

    ShiftTemplate createShiftTemplate(ShiftTemplate template);

    List<ShiftTemplate> getShiftTemplatesByDepartment(String department);

    RosterPeriod createRosterPeriod(RosterPeriod period);

    ShiftConflictResult validateShiftConflicts(String userId, LocalDate date, Instant startDateTime, Instant endDateTime);

    ShiftAssignment assignShift(AssignShiftRequest request);

    void cancelShiftAssignment(String assignmentId);

    List<ShiftAssignment> getAssignmentsByPeriod(String rosterPeriodId);

    List<ShiftAssignment> getStaffShifts(String userId, LocalDate start, LocalDate end);
}

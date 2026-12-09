package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.HrReportingAssignment;
import com.hospital.backend.repository.hr.HrReportingAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HrReportingStructureService {

    private final HrReportingAssignmentRepository repository;

    public HrReportingAssignment assignManager(HrReportingAssignment assignment) {
        if (assignment.getEmployeeId().equals(assignment.getManagerEmployeeId())) {
            throw new IllegalArgumentException("Employee cannot report to themselves");
        }
        if (assignment.getManagerEmployeeId() != null) {
            repository.findByEmployeeId(assignment.getManagerEmployeeId()).ifPresent(mgr -> {
                if (!mgr.getFacilityId().equals(assignment.getFacilityId())) {
                    throw new SecurityException("Cross-facility reporting assignment is denied");
                }
                if (assignment.getEmployeeId().equals(mgr.getManagerEmployeeId())) {
                    throw new IllegalStateException("Reporting hierarchy cycle detected");
                }
            });
        }
        return repository.save(assignment);
    }
}

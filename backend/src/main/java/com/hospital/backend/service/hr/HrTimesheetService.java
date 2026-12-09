package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.HrTimesheet;
import com.hospital.backend.repository.hr.HrTimesheetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HrTimesheetService {

    private final HrTimesheetRepository repository;

    public HrTimesheet approveTimesheet(String timesheetId, String managerId) {
        HrTimesheet ts = repository.findById(timesheetId)
                .orElseThrow(() -> new IllegalArgumentException("Timesheet not found"));
        if ("APPROVED".equals(ts.getStatus())) {
            throw new IllegalStateException("Finalized timesheet cannot be modified");
        }
        ts.setStatus("APPROVED");
        ts.setApprovedByManagerId(managerId);
        return repository.save(ts);
    }

    public boolean isEligibleForPayroll(HrTimesheet ts) {
        return "APPROVED".equals(ts.getStatus());
    }
}

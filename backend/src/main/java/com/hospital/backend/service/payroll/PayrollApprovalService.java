package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollApprovalService {

    private final PayrollRunRepository repository;

    public PayrollRun approveRun(String runId, String approverStaffId) {
        PayrollRun run = repository.findById(runId)
                .orElseThrow(() -> new IllegalArgumentException("PayrollRun not found"));
        if (approverStaffId.equals(run.getPreparedByStaffId())) {
            throw new SecurityException("Maker-checker violation: preparer cannot approve own payroll run");
        }
        if (!"CALCULATED".equals(run.getStatus()) && !"UNDER_REVIEW".equals(run.getStatus())) {
            throw new IllegalStateException("PayrollRun is not in reviewable state");
        }
        run.setStatus("APPROVED");
        run.setApprovedByStaffId(approverStaffId);
        return repository.save(run);
    }
}

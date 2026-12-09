package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollFinalizationService {

    private final PayrollRunRepository runRepository;
    private final PayrollStatutoryPolicyService policyService;

    public PayrollRun finalizeRun(String runId) {
        PayrollRun run = runRepository.findById(runId)
                .orElseThrow(() -> new IllegalArgumentException("PayrollRun not found"));
        if ("FINALIZED_LOCKED".equals(run.getStatus())) {
            throw new IllegalStateException("PayrollRun already finalized");
        }
        if (!"APPROVED".equals(run.getStatus())) {
            throw new IllegalStateException("PayrollRun must be APPROVED before finalization");
        }
        policyService.requireVerifiedPolicy(run.getFacilityId());
        run.setStatus("FINALIZED_LOCKED");
        return runRepository.save(run);
    }
}

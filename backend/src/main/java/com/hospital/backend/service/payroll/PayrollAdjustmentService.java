package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollAdjustment;
import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollAdjustmentRepository;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollAdjustmentService {

    private final PayrollRunRepository runRepository;
    private final PayrollAdjustmentRepository adjustmentRepository;

    public PayrollAdjustment createCompensatingAdjustment(
            String originalRunId,
            String employeeId,
            String adjustmentType,
            BigDecimal deltaAmountLkr,
            String reason) {
        PayrollRun run = runRepository.findById(originalRunId)
                .orElseThrow(() -> new IllegalArgumentException("Original PayrollRun not found"));
        if (!"FINALIZED_LOCKED".equals(run.getStatus())) {
            throw new IllegalStateException("Compensating adjustments apply only to FINALIZED_LOCKED runs");
        }
        PayrollAdjustment adj = PayrollAdjustment.builder()
                .originalRunId(originalRunId)
                .employeeId(employeeId)
                .adjustmentType(adjustmentType)
                .deltaAmountLkr(deltaAmountLkr)
                .reason(reason)
                .createdAt(Instant.now())
                .build();
        return adjustmentRepository.save(adj);
    }
}

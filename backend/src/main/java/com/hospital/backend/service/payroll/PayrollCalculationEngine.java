package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollStatutoryPolicy;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollCalculationEngine {

    private final PayrollStatutoryPolicyService policyService;

    public Map<String, BigDecimal> calculate(
            String facilityId,
            BigDecimal basicSalary,
            BigDecimal additionalEarnings,
            BigDecimal authorizedDeductions) {
        PayrollStatutoryPolicy policy = policyService.requireVerifiedPolicy(facilityId);
        BigDecimal gross = basicSalary.add(additionalEarnings).setScale(2, RoundingMode.HALF_UP);
        BigDecimal empEpf = basicSalary.multiply(policy.getEpfEmployeeRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal employerEpf = basicSalary.multiply(policy.getEpfEmployerRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal employerEtf = basicSalary.multiply(policy.getEtfEmployerRate()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = gross.subtract(authorizedDeductions).subtract(empEpf).setScale(2, RoundingMode.HALF_UP);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Calculated net salary cannot be negative");
        }
        BigDecimal totalEmployerCost = gross.add(employerEpf).add(employerEtf).setScale(2, RoundingMode.HALF_UP);
        return Map.of(
                "grossSalary", gross,
                "employeeEpf", empEpf,
                "employerEpf", employerEpf,
                "employerEtf", employerEtf,
                "netSalary", net,
                "totalEmployerCost", totalEmployerCost
        );
    }
}

package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollSalaryStructure;
import com.hospital.backend.repository.payroll.PayrollSalaryStructureRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollSalaryStructureService {

    private final PayrollSalaryStructureRepository repository;

    public PayrollSalaryStructure saveStructure(PayrollSalaryStructure structure) {
        if (structure.getBasicSalary() == null || structure.getBasicSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Basic salary must be non-negative");
        }
        structure.setBasicSalary(structure.getBasicSalary().setScale(2, RoundingMode.HALF_UP));
        BigDecimal fixed = structure.getFixedAllowance() == null ? BigDecimal.ZERO : structure.getFixedAllowance();
        structure.setFixedAllowance(fixed.setScale(2, RoundingMode.HALF_UP));
        return repository.save(structure);
    }
}

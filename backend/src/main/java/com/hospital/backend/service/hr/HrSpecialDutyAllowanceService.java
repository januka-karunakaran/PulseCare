package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.HrSpecialDutyAllowance;
import com.hospital.backend.repository.hr.HrSpecialDutyAllowanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HrSpecialDutyAllowanceService {

    private final HrSpecialDutyAllowanceRepository repository;

    public HrSpecialDutyAllowance grantAllowance(HrSpecialDutyAllowance allowance) {
        repository.findByEmployeeIdAndDutyDateAndDutyType(
                allowance.getEmployeeId(), allowance.getDutyDate(), allowance.getDutyType())
                .ifPresent(existing -> {
                    throw new IllegalStateException("Duplicate special duty allowance");
                });
        return repository.save(allowance);
    }
}

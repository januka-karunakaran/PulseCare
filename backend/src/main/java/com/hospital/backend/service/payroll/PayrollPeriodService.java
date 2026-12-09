package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollPeriod;
import com.hospital.backend.repository.payroll.PayrollPeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollPeriodService {

    private final PayrollPeriodRepository repository;

    public PayrollPeriod createPeriod(PayrollPeriod period) {
        if (period.getEndDate().isBefore(period.getStartDate())) {
            throw new IllegalArgumentException("Payroll period endDate cannot be before startDate");
        }
        repository.findByPeriodCodeAndFacilityId(period.getPeriodCode(), period.getFacilityId())
                .ifPresent(p -> {
                    throw new IllegalStateException("Conflicting payroll period " + period.getPeriodCode());
                });
        return repository.save(period);
    }
}

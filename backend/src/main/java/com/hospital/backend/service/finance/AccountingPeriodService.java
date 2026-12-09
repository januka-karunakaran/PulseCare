package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.AccountingPeriod;
import com.hospital.backend.repository.finance.AccountingPeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountingPeriodService {

    private final AccountingPeriodRepository repository;

    public AccountingPeriod requireOpenPeriod(String periodCode, String facilityId) {
        AccountingPeriod period = repository.findByPeriodCodeAndFacilityId(periodCode, facilityId)
                .orElseThrow(() -> new IllegalArgumentException("Accounting period not found: " + periodCode));
        if (!"OPEN".equals(period.getStatus())) {
            throw new IllegalStateException("Cannot post to CLOSED accounting period: " + periodCode);
        }
        return period;
    }
}

package com.hospital.backend.service.hr;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;

@Service
public class HrLeavePayrollBridgeService {

    public BigDecimal calculateUnpaidDaysInPeriod(
            LocalDate leaveStart,
            LocalDate leaveEnd,
            LocalDate periodStart,
            LocalDate periodEnd,
            boolean paidLeave) {
        if (paidLeave || leaveEnd.isBefore(periodStart) || leaveStart.isAfter(periodEnd)) {
            return BigDecimal.ZERO;
        }
        LocalDate effectiveStart = leaveStart.isBefore(periodStart) ? periodStart : leaveStart;
        LocalDate effectiveEnd = leaveEnd.isAfter(periodEnd) ? periodEnd : leaveEnd;
        long days = ChronoUnit.DAYS.between(effectiveStart, effectiveEnd) + 1;
        return BigDecimal.valueOf(Math.max(0, days));
    }
}

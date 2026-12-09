package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.hr.HrSpecialDutyAllowance;
import com.hospital.backend.repository.hr.HrSpecialDutyAllowanceRepository;
import com.hospital.backend.service.hr.HrSpecialDutyAllowanceService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class HrSpecialDutyAllowanceServiceTest {

    @Test
    void preventsDuplicateAllowanceGeneration() {
        HrSpecialDutyAllowanceRepository repo = mock(HrSpecialDutyAllowanceRepository.class);
        HrSpecialDutyAllowanceService service = new HrSpecialDutyAllowanceService(repo);
        LocalDate date = LocalDate.of(2026, 12, 9);

        HrSpecialDutyAllowance allowance = HrSpecialDutyAllowance.builder()
                .employeeId("emp-1")
                .dutyDate(date)
                .dutyType("NIGHT_SHIFT")
                .amountLkr(new BigDecimal("1500.00"))
                .build();
        when(repo.findByEmployeeIdAndDutyDateAndDutyType("emp-1", date, "NIGHT_SHIFT"))
                .thenReturn(Optional.of(allowance));
        assertThrows(IllegalStateException.class, () -> service.grantAllowance(allowance));
    }
}

package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollPeriod;
import com.hospital.backend.repository.payroll.PayrollPeriodRepository;
import com.hospital.backend.service.payroll.PayrollPeriodService;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayrollPeriodServiceTest {

    @Test
    void rejectsConflictingPayrollPeriod() {
        PayrollPeriodRepository repo = mock(PayrollPeriodRepository.class);
        PayrollPeriodService service = new PayrollPeriodService(repo);
        PayrollPeriod period = PayrollPeriod.builder()
                .periodCode("2026-12")
                .facilityId("fac-1")
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .build();
        when(repo.findByPeriodCodeAndFacilityId("2026-12", "fac-1")).thenReturn(Optional.of(period));
        assertThrows(IllegalStateException.class, () -> service.createPeriod(period));
    }
}

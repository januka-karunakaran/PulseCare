package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollPayslip;
import com.hospital.backend.repository.payroll.PayrollPayslipRepository;
import com.hospital.backend.service.payroll.PayrollPayslipService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PayrollPayslipServiceTest {

    @Test
    void preventsPayslipIdorAndCrossFacilityLeakage() {
        PayrollPayslipRepository repo = mock(PayrollPayslipRepository.class);
        PayrollPayslipService service = new PayrollPayslipService(repo);
        PayrollPayslip slip = PayrollPayslip.builder()
                .id("ps-1")
                .employeeId("emp-1")
                .facilityId("fac-1")
                .build();
        when(repo.findById("ps-1")).thenReturn(Optional.of(slip));

        assertThrows(SecurityException.class, () -> service.getOwnPayslip("ps-1", "emp-2", "fac-1"));
        assertThrows(SecurityException.class, () -> service.getOwnPayslip("ps-1", "emp-1", "fac-2"));
        assertEquals("ps-1", service.getOwnPayslip("ps-1", "emp-1", "fac-1").getId());
    }
}

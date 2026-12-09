package com.hospital.backend.phase13;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.payroll.PayrollDeductionRule;
import com.hospital.backend.model.payroll.PayrollPayslip;
import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollPayslipRepository;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import com.hospital.backend.service.payroll.PayrollApprovalService;
import com.hospital.backend.service.payroll.PayrollDeductionService;
import com.hospital.backend.service.payroll.PayrollPayslipService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class Phase13SecurityAuthorizationTest {

    @Test
    void enforcesIdorMakerCheckerAndUnauthorizedDeductionGuards() {
        PayrollPayslipRepository slipRepo = mock(PayrollPayslipRepository.class);
        when(slipRepo.findById("ps-1")).thenReturn(Optional.of(
                PayrollPayslip.builder().id("ps-1").employeeId("emp-1").facilityId("fac-1").build()));
        PayrollPayslipService slipService = new PayrollPayslipService(slipRepo);
        assertThrows(SecurityException.class, () -> slipService.getOwnPayslip("ps-1", "emp-2", "fac-1"));

        PayrollRunRepository runRepo = mock(PayrollRunRepository.class);
        when(runRepo.findById("run-1")).thenReturn(Optional.of(
                PayrollRun.builder().id("run-1").preparedByStaffId("prep-1").status("CALCULATED").build()));
        PayrollApprovalService approvalService = new PayrollApprovalService(runRepo);
        assertThrows(SecurityException.class, () -> approvalService.approveRun("run-1", "prep-1"));

        PayrollDeductionService deductionService = new PayrollDeductionService();
        assertThrows(SecurityException.class, () -> deductionService.applyAuthorizedDeduction(
                new BigDecimal("1000.00"),
                PayrollDeductionRule.builder().amountLkr(new BigDecimal("100.00")).authorized(false).build()));
    }
}

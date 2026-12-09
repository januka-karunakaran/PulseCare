package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollPayslip;
import com.hospital.backend.repository.payroll.PayrollPayslipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollPayslipService {

    private final PayrollPayslipRepository repository;

    public PayrollPayslip getOwnPayslip(String payslipId, String requestingEmployeeId, String facilityId) {
        PayrollPayslip payslip = repository.findById(payslipId)
                .orElseThrow(() -> new IllegalArgumentException("Payslip not found"));
        if (!payslip.getEmployeeId().equals(requestingEmployeeId) || !payslip.getFacilityId().equals(facilityId)) {
            throw new SecurityException("Payslip IDOR / cross-facility access denied");
        }
        return payslip;
    }
}

package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollPayslip;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollPayslipRepository extends MongoRepository<PayrollPayslip, String> {
}

package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollAdjustment;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollAdjustmentRepository extends MongoRepository<PayrollAdjustment, String> {
}

package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollDeductionRule;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollDeductionRuleRepository extends MongoRepository<PayrollDeductionRule, String> {
}

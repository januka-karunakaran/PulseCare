package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollEarningRule;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollEarningRuleRepository extends MongoRepository<PayrollEarningRule, String> {
}

package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollSalaryStructure;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollSalaryStructureRepository extends MongoRepository<PayrollSalaryStructure, String> {
}

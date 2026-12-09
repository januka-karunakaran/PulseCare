package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollPeriod;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollPeriodRepository extends MongoRepository<PayrollPeriod, String> {
    Optional<PayrollPeriod> findByPeriodCodeAndFacilityId(String periodCode, String facilityId);
}

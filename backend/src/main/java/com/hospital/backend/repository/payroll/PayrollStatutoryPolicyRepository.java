package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollStatutoryPolicy;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollStatutoryPolicyRepository extends MongoRepository<PayrollStatutoryPolicy, String> {
    Optional<PayrollStatutoryPolicy> findByFacilityIdAndStatus(String facilityId, String status);
}

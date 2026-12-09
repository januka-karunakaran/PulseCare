package com.hospital.backend.repository.payroll;

import com.hospital.backend.model.payroll.PayrollRun;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PayrollRunRepository extends MongoRepository<PayrollRun, String> {
    Optional<PayrollRun> findByIdempotencyKey(String idempotencyKey);
}

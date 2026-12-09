package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollRun;
import com.hospital.backend.repository.payroll.PayrollRunRepository;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollRunService {

    private final PayrollRunRepository repository;

    public PayrollRun createRun(String periodId, String facilityId, String preparedByStaffId, String idempotencyKey) {
        Optional<PayrollRun> existing = repository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        PayrollRun run = PayrollRun.builder()
                .periodId(periodId)
                .facilityId(facilityId)
                .preparedByStaffId(preparedByStaffId)
                .idempotencyKey(idempotencyKey)
                .status("CALCULATED")
                .createdAt(Instant.now())
                .build();
        return repository.save(run);
    }
}

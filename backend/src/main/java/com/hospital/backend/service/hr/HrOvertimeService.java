package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.HrOvertimeRequest;
import com.hospital.backend.repository.hr.HrOvertimeRequestRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HrOvertimeService {

    private final HrOvertimeRequestRepository repository;

    public HrOvertimeRequest submitOvertime(HrOvertimeRequest request) {
        if (request.getHours() == null || request.getHours().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Overtime hours must be positive");
        }
        if (request.getEndUtc().isBefore(request.getStartUtc())) {
            throw new IllegalArgumentException("Overtime endUtc cannot be before startUtc");
        }
        return repository.save(request);
    }
}

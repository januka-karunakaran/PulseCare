package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyCriticalFinding;
import com.hospital.backend.repository.RadiologyCriticalFindingRepository;
import com.hospital.backend.service.RadiologyCriticalFindingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RadiologyCriticalFindingServiceImpl implements RadiologyCriticalFindingService {

    private final RadiologyCriticalFindingRepository repository;

    @Override
    public RadiologyCriticalFinding flagCritical(String reportId, String actorId) {
        return repository.findByReportId(reportId).orElseGet(() -> repository.save(
                RadiologyCriticalFinding.builder()
                        .reportId(reportId)
                        .flaggedBy(actorId)
                        .flaggedAt(Instant.now())
                        .acknowledged(false)
                        .build()));
    }

    @Override
    public RadiologyCriticalFinding acknowledge(String reportId, String clinicianId) {
        RadiologyCriticalFinding cf = repository.findByReportId(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Critical finding not found for report: " + reportId));
        if (cf.isAcknowledged()) {
            return cf;
        }
        cf.setAcknowledged(true);
        cf.setAcknowledgedBy(clinicianId);
        cf.setAcknowledgedAt(Instant.now());
        return repository.save(cf);
    }
}

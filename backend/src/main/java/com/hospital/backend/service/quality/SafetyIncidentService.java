package com.hospital.backend.service.quality;

import com.hospital.backend.model.quality.SafetyIncidentReport;
import com.hospital.backend.repository.quality.SafetyIncidentReportRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SafetyIncidentService {

    private final SafetyIncidentReportRepository repository;

    public SafetyIncidentReport submit(SafetyIncidentReport report) {
        report.setStatus("SUBMITTED");
        report.setReportedAtUtc(Instant.now());
        return repository.save(report);
    }

    public List<SafetyIncidentReport> listByFacility(String facilityId) {
        return repository.findByFacilityId(facilityId);
    }
}

package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.ManualLocationReport;
import com.hospital.backend.repository.transport.ManualLocationReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ManualLocationReportService {
    private final ManualLocationReportRepository reportRepository;

    public ManualLocationReport recordLocation(ManualLocationReport report) {
        report.setSource("MANUAL_NOT_LIVE");
        reportRepository.findTopByDispatchNumberOrderByObservedAtUtcDesc(report.getDispatchNumber())
            .ifPresent(latest -> {
                if (report.getObservedAtUtc() != null && latest.getObservedAtUtc() != null
                    && report.getObservedAtUtc().isBefore(latest.getObservedAtUtc())) {
                    report.setStale(true);
                }
            });
        return reportRepository.save(report);
    }
}

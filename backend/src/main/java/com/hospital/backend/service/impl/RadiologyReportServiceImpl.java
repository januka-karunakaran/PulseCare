package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyReport;
import com.hospital.backend.repository.RadiologyReportRepository;
import com.hospital.backend.service.RadiologyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RadiologyReportServiceImpl implements RadiologyReportService {

    private final RadiologyReportRepository repository;

    @Override
    public RadiologyReport saveDraft(String orderId, String studyInstanceUid, String patientId, String findings, String impression) {
        return repository.save(RadiologyReport.builder()
                .orderId(orderId)
                .studyInstanceUid(studyInstanceUid)
                .patientId(patientId)
                .findings(findings)
                .impression(impression)
                .status("DRAFT")
                .build());
    }

    @Override
    public RadiologyReport signFinal(String reportId, String radiologistId) {
        RadiologyReport report = repository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        if ("FINAL_SIGNED".equals(report.getStatus())) {
            throw new IllegalStateException("Report is already signed and immutable");
        }
        report.setStatus("FINAL_SIGNED");
        report.setSignedBy(radiologistId);
        report.setSignedAt(Instant.now());
        return repository.save(report);
    }

    @Override
    public RadiologyReport amendReport(String reportId, String newFindings, String newImpression, String radiologistId) {
        RadiologyReport original = repository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        return repository.save(RadiologyReport.builder()
                .orderId(original.getOrderId())
                .studyInstanceUid(original.getStudyInstanceUid())
                .patientId(original.getPatientId())
                .findings(newFindings)
                .impression(newImpression)
                .status("AMENDED")
                .signedBy(radiologistId)
                .signedAt(Instant.now())
                .amendmentOfReportId(original.getId())
                .build());
    }

    @Override
    public RadiologyReport releaseToPatient(String reportId, String actorId) {
        RadiologyReport report = repository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found: " + reportId));
        if ("DRAFT".equals(report.getStatus())) {
            throw new IllegalStateException("Cannot release unsigned DRAFT report");
        }
        return report;
    }
}

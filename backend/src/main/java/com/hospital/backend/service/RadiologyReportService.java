package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyReport;

public interface RadiologyReportService {
    RadiologyReport saveDraft(String orderId, String studyInstanceUid, String patientId, String findings, String impression);
    RadiologyReport signFinal(String reportId, String radiologistId);
    RadiologyReport amendReport(String reportId, String newFindings, String newImpression, String radiologistId);
    RadiologyReport releaseToPatient(String reportId, String actorId);
}

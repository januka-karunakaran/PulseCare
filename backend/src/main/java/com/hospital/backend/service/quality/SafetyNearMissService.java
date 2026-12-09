package com.hospital.backend.service.quality;

import com.hospital.backend.model.quality.SafetyIncidentReport;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SafetyNearMissService {

    public Map<String, Object> projectForViewer(SafetyIncidentReport report, String viewerRole) {
        boolean canSeeReporter = "SAFETY_OFFICER".equals(viewerRole) || "ADMIN".equals(viewerRole);
        return Map.of(
                "id", report.getId() == null ? "" : report.getId(),
                "category", report.getCategory() == null ? "" : report.getCategory(),
                "reporterStaffId", canSeeReporter && report.getReporterStaffId() != null
                        ? report.getReporterStaffId()
                        : "[REDACTED_REPORTER]"
        );
    }
}

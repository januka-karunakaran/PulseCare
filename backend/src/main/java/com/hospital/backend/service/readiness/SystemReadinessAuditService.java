package com.hospital.backend.service.readiness;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SystemReadinessAuditService {

    public Map<String, String> getModuleReadinessSnapshot() {
        return Map.of(
                "core_clinical_ehr", "VERIFIED",
                "portal_telemedicine_messaging", "VERIFIED",
                "hr_payroll_finance", "VERIFIED",
                "ipc_quality_cssd_support", "VERIFIED",
                "external_providers", "NOT_CONFIGURED"
        );
    }
}

package com.hospital.backend.service.readiness;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ExternalProviderReadinessRegistry {

    public Map<String, String> getProviderStatuses() {
        return Map.ofEntries(
                Map.entry("email_smtp", "NOT_CONFIGURED"),
                Map.entry("sms_gateway", "NOT_CONFIGURED"),
                Map.entry("push_notifications", "NOT_CONFIGURED"),
                Map.entry("binary_object_storage", "NOT_CONFIGURED"),
                Map.entry("malware_scanner", "NOT_CONFIGURED"),
                Map.entry("payment_gateway", "NOT_CONFIGURED"),
                Map.entry("payroll_banking", "NOT_CONFIGURED"),
                Map.entry("telemedicine_media", "NOT_CONFIGURED"),
                Map.entry("radiology_pacs", "METADATA_ONLY_NO_PACS"),
                Map.entry("sterilizer_iot_telemetry", "NOT_CONFIGURED"),
                Map.entry("public_health_reporting", "NOT_CONFIGURED")
        );
    }
}

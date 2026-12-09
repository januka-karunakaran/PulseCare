package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalContactPreference;
import com.hospital.backend.repository.portal.PortalContactPreferenceRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalContactVerificationService {

    private final PortalContactPreferenceRepository preferenceRepository;

    public String getOutboundChannelStatus() {
        return "NOT_CONFIGURED";
    }

    public PortalContactPreference updatePreferences(String patientId, boolean operationalAlerts, boolean marketingOptIn) {
        PortalContactPreference pref = preferenceRepository.findByPatientId(patientId)
                .orElse(PortalContactPreference.builder().patientId(patientId).build());
        pref.setOperationalAlertsEnabled(operationalAlerts);
        pref.setMarketingOptIn(marketingOptIn);
        pref.setUpdatedAt(Instant.now());
        return preferenceRepository.save(pref);
    }

    public void assertCanDispatchOutbound(String patientId, String channel) {
        if ("NOT_CONFIGURED".equals(getOutboundChannelStatus())) {
            throw new IllegalStateException("Outbound channel " + channel + " is NOT_CONFIGURED");
        }
        PortalContactPreference pref = preferenceRepository.findByPatientId(patientId)
                .orElseThrow(() -> new SecurityException("No contact preference found"));
        if (pref.isSuppressed()) {
            throw new SecurityException("Patient contact is suppressed");
        }
        if ("EMAIL".equalsIgnoreCase(channel) && !pref.isEmailVerified()) {
            throw new SecurityException("Email is not verified");
        }
        if ("SMS".equalsIgnoreCase(channel) && !pref.isPhoneVerified()) {
            throw new SecurityException("Phone is not verified");
        }
    }
}

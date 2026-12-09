package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TelemedicineInformedConsent;
import com.hospital.backend.repository.portal.TelemedicineInformedConsentRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelemedicineConsentService {

    private final TelemedicineInformedConsentRepository consentRepository;

    public void requireActiveConsent(String appointmentId) {
        TelemedicineInformedConsent consent = consentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new SecurityException("Telemedicine informed consent not recorded"));
        if (consent.isWithdrawn()) {
            throw new SecurityException("Telemedicine informed consent has been withdrawn");
        }
    }

    public TelemedicineInformedConsent withdrawConsent(String appointmentId) {
        TelemedicineInformedConsent consent = consentRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Consent record not found"));
        consent.setWithdrawn(true);
        consent.setWithdrawnAt(Instant.now());
        return consentRepository.save(consent);
    }
}

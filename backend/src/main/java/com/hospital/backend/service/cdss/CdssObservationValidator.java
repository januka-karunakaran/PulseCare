package com.hospital.backend.service.cdss;

import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.ClinicalObservation;
import org.springframework.stereotype.Component;

@Component
public class CdssObservationValidator {

    public void validateForCdss(ClinicalObservation obs) {
        if (obs == null) {
            throw new BadRequestException("Clinical observation payload is required");
        }
        if (obs.getPatientId() == null || obs.getPatientId().isBlank()) {
            throw new BadRequestException("patientId is required for CDSS observation");
        }
        if (obs.getRespiratoryRate() != null && (obs.getRespiratoryRate() < 2 || obs.getRespiratoryRate() > 100)) {
            throw new BadRequestException("Respiratory rate out of physiological range (2-100 breaths/min)");
        }
        if (obs.getOxygenSaturation() != null && (obs.getOxygenSaturation() < 40 || obs.getOxygenSaturation() > 100)) {
            throw new BadRequestException("Oxygen saturation out of physiological range (40-100%)");
        }
        if (obs.getSystolicBp() != null && (obs.getSystolicBp() < 30 || obs.getSystolicBp() > 320)) {
            throw new BadRequestException("Systolic BP out of physiological range (30-320 mmHg)");
        }
        if (obs.getHeartRate() != null && (obs.getHeartRate() < 15 || obs.getHeartRate() > 300)) {
            throw new BadRequestException("Pulse rate out of physiological range (15-300 bpm)");
        }
        if (obs.getTemperature() != null && (obs.getTemperature() < 25.0 || obs.getTemperature() > 46.0)) {
            throw new BadRequestException("Temperature out of physiological range (25.0-46.0 C)");
        }
        if (obs.getOxygenSaturation() != null && obs.getOxygenSaturationScale() == null) {
            throw new BadRequestException("oxygenSaturationScale must be explicitly specified when SpO2 is recorded");
        }
    }
}

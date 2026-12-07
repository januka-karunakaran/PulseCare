package com.hospital.backend.service;

import com.hospital.backend.model.EdVitalObservation;

import java.time.Instant;
import java.util.List;

public interface EdVitalService {
    EdVitalObservation recordManualVital(String visitId, String vitalType, String value, String unit, Instant recordedAt, String actorId);
    List<EdVitalObservation> getVitals(String visitId);
}

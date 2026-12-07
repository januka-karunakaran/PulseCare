package com.hospital.backend.service;

import com.hospital.backend.model.IcuObservation;

import java.time.Instant;
import java.util.List;

public interface IcuObservationService {
    IcuObservation recordObservation(String encounterId, String patientId, String metricCode, String value, String unit, Instant collectedAt, String actorId);
    List<IcuObservation> getFlowsheet(String encounterId);
}

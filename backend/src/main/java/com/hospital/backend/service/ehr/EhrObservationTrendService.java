package com.hospital.backend.service.ehr;

import com.hospital.backend.dto.ehr.EhrObservationTrendDTO;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class EhrObservationTrendService {

    public EhrObservationTrendDTO normalizeManualObservation(String code, String value, String unit, Instant observedAtUtc) {
        return new EhrObservationTrendDTO(code, value, unit, "MANUAL_NOT_LIVE", observedAtUtc);
    }
}

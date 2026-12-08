package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrBreakGlassEvent;
import com.hospital.backend.repository.ehr.EhrBreakGlassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class EhrBreakGlassService {
    private final EhrBreakGlassRepository repository;

    public EhrBreakGlassEvent requestEmergencyAccess(String patientId, String actorId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new SecurityException("Explicit emergency reason required for break-glass access");
        }
        EhrBreakGlassEvent ev = new EhrBreakGlassEvent();
        ev.setPatientId(patientId);
        ev.setActorId(actorId);
        ev.setReason(reason);
        ev.setExpiresAtUtc(Instant.now().plus(2, ChronoUnit.HOURS));
        return repository.save(ev);
    }
}

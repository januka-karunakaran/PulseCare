package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcIsolationPrecaution;
import com.hospital.backend.repository.ipc.IpcIsolationPrecautionRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IpcIsolationService {

    private final IpcIsolationPrecautionRepository repository;

    public IpcIsolationPrecaution initiate(IpcIsolationPrecaution precaution) {
        if (precaution.getOrderingClinicianId() == null || precaution.getOrderingClinicianId().isBlank()) {
            throw new SecurityException("Authorized ordering clinician is required");
        }
        precaution.setStatus("ACTIVE");
        precaution.setStartedAtUtc(Instant.now());
        return repository.save(precaution);
    }

    public IpcIsolationPrecaution discontinue(String id, String clinicianId) {
        if (clinicianId == null || clinicianId.isBlank()) {
            throw new SecurityException("Authorized clinician is required to discontinue isolation");
        }
        IpcIsolationPrecaution p = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Isolation record not found"));
        p.setStatus("DISCONTINUED");
        p.setDiscontinuedByClinicianId(clinicianId);
        p.setDiscontinuedAtUtc(Instant.now());
        return repository.save(p);
    }
}

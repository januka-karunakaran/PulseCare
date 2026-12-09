package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcSurveillanceCase;
import com.hospital.backend.repository.ipc.IpcSurveillanceCaseRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IpcSurveillanceService {

    private final IpcSurveillanceCaseRepository repository;

    public IpcSurveillanceCase confirmCase(String caseId, String clinicianId) {
        if (clinicianId == null || clinicianId.isBlank()) {
            throw new SecurityException("Authorized clinician review is required to confirm infection case");
        }
        IpcSurveillanceCase c = repository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Surveillance case not found"));
        c.setClassification("CONFIRMED");
        c.setReviewedByClinicianId(clinicianId);
        return repository.save(c);
    }

    public List<IpcSurveillanceCase> listByFacility(String facilityId) {
        return repository.findByFacilityId(facilityId);
    }
}

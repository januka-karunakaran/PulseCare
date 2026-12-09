package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcExposureInvestigation;
import com.hospital.backend.repository.ipc.IpcExposureInvestigationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IpcExposureService {

    private final IpcExposureInvestigationRepository repository;

    public IpcExposureInvestigation getRestricted(String id, String role, String facilityId) {
        if (!"IPC_OFFICER".equals(role) && !"ADMIN".equals(role)) {
            throw new SecurityException("Exposure investigation access restricted to IPC_OFFICER or ADMIN");
        }
        IpcExposureInvestigation inv = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exposure investigation not found"));
        if (!inv.getFacilityId().equals(facilityId)) {
            throw new SecurityException("Cross-facility exposure access denied");
        }
        return inv;
    }
}

package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CssdDistributionRecallService {

    private final CssdInstrumentTrayRepository repository;

    public CssdInstrumentTray issueTray(String trayId, String departmentId) {
        CssdInstrumentTray tray = repository.findById(trayId)
                .orElseThrow(() -> new IllegalArgumentException("Tray not found"));
        if ("RECALLED".equals(tray.getProcessingStatus())
                || "QUARANTINED_FAILED".equals(tray.getProcessingStatus())
                || !"RELEASED_STERILE".equals(tray.getProcessingStatus())) {
            throw new IllegalStateException("Cannot issue unapproved, quarantined, or recalled tray");
        }
        tray.setProcessingStatus("ISSUED");
        return repository.save(tray);
    }
}

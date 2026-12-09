package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CssdDecontaminationService {

    private final CssdInstrumentTrayRepository repository;

    public CssdInstrumentTray completeDecontamination(String trayId, String operatorId) {
        if (operatorId == null || operatorId.isBlank()) {
            throw new SecurityException("Operator confirmation required");
        }
        CssdInstrumentTray tray = repository.findById(trayId)
                .orElseThrow(() -> new IllegalArgumentException("Tray not found"));
        tray.setProcessingStatus("DECONTAMINATED");
        return repository.save(tray);
    }

    public void requireDecontaminatedBeforeSterilization(CssdInstrumentTray tray) {
        if (!"DECONTAMINATED".equals(tray.getProcessingStatus()) && !"PACKAGED".equals(tray.getProcessingStatus())) {
            throw new IllegalStateException("Tray cannot advance to sterilization before decontamination");
        }
    }
}

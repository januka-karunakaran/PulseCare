package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CssdPackagingService {

    private final CssdInstrumentTrayRepository repository;

    public CssdInstrumentTray packageTray(String trayId, boolean countVerified, boolean damaged) {
        if (!countVerified || damaged) {
            throw new IllegalStateException("Cannot package damaged or incomplete tray");
        }
        CssdInstrumentTray tray = repository.findById(trayId)
                .orElseThrow(() -> new IllegalArgumentException("Tray not found"));
        tray.setProcessingStatus("PACKAGED");
        return repository.save(tray);
    }
}

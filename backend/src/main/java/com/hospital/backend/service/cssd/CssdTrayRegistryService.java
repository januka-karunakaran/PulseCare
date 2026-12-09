package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.repository.cssd.CssdInstrumentTrayRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CssdTrayRegistryService {

    private final CssdInstrumentTrayRepository repository;

    public CssdInstrumentTray registerTray(CssdInstrumentTray tray) {
        repository.findByTrayCode(tray.getTrayCode()).ifPresent(t -> {
            throw new IllegalStateException("Duplicate CSSD trayCode: " + tray.getTrayCode());
        });
        return repository.save(tray);
    }

    public List<CssdInstrumentTray> listByFacility(String facilityId) {
        return repository.findByFacilityId(facilityId);
    }
}

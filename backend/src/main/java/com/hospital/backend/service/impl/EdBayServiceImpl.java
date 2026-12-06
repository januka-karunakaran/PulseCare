package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdBay;
import com.hospital.backend.repository.EdBayRepository;
import com.hospital.backend.service.EdBayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EdBayServiceImpl implements EdBayService {

    private final EdBayRepository repository;

    @Override
    public EdBay createBay(String siteId, String zoneCode, String bayCode) {
        if (repository.existsBySiteIdAndZoneCodeAndBayCode(siteId, zoneCode, bayCode)) {
            throw new IllegalArgumentException("ED bay already exists: " + bayCode);
        }
        return repository.save(EdBay.builder()
                .siteId(siteId)
                .zoneCode(zoneCode)
                .bayCode(bayCode)
                .status("AVAILABLE")
                .build());
    }

    @Override
    public boolean isBayAvailable(String bayId) {
        return repository.findById(bayId)
                .map(b -> "AVAILABLE".equals(b.getStatus()))
                .orElse(false);
    }
}

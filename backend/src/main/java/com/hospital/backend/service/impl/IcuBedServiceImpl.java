package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuBed;
import com.hospital.backend.repository.IcuBedRepository;
import com.hospital.backend.service.IcuBedService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IcuBedServiceImpl implements IcuBedService {

    private final IcuBedRepository repository;

    @Override
    public IcuBed registerBed(String siteId, String unitCode, String bedCode, boolean ventilatorReady, boolean isolationBed) {
        if (repository.existsBySiteIdAndUnitCodeAndBedCode(siteId, unitCode, bedCode)) {
            throw new IllegalArgumentException("ICU bed already exists: " + bedCode);
        }
        return repository.save(IcuBed.builder()
                .siteId(siteId)
                .unitCode(unitCode)
                .bedCode(bedCode)
                .ventilatorReady(ventilatorReady)
                .isolationBed(isolationBed)
                .status("AVAILABLE")
                .build());
    }

    @Override
    public boolean isBedAvailable(String bedId) {
        return repository.findById(bedId).map(b -> "AVAILABLE".equals(b.getStatus())).orElse(false);
    }
}

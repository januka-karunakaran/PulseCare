package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuUnit;
import com.hospital.backend.repository.IcuUnitRepository;
import com.hospital.backend.service.IcuUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IcuUnitServiceImpl implements IcuUnitService {

    private final IcuUnitRepository repository;

    @Override
    public IcuUnit createUnit(String siteId, String unitCode, String name, int capacity, boolean isolationCapable) {
        if (repository.existsBySiteIdAndUnitCode(siteId, unitCode)) {
            throw new IllegalArgumentException("ICU unit already exists: " + unitCode);
        }
        return repository.save(IcuUnit.builder()
                .siteId(siteId)
                .unitCode(unitCode)
                .name(name)
                .operationalCapacity(capacity)
                .isolationCapable(isolationCapable)
                .status("ACTIVE")
                .build());
    }
}

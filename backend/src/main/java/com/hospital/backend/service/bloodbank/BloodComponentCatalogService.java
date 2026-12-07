package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodComponentCatalog;
import com.hospital.backend.repository.bloodbank.BloodComponentCatalogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BloodComponentCatalogService {
    private final BloodComponentCatalogRepository catalogRepository;

    public BloodComponentCatalog createComponent(BloodComponentCatalog component) {
        if (component.isActive() && !component.isPolicyApproved()) {
            throw new IllegalStateException("Cannot activate blood component without approved institutional policy");
        }
        return catalogRepository.save(component);
    }

    public List<BloodComponentCatalog> listAll() {
        return catalogRepository.findAll();
    }
}

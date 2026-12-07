package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionAdministration;
import com.hospital.backend.repository.bloodbank.TransfusionAdministrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransfusionAdministrationService {
    private final TransfusionAdministrationRepository adminRepository;

    public TransfusionAdministration startAdministration(TransfusionAdministration admin) {
        if (admin.getIdempotencyKey() != null) {
            var existing = adminRepository.findByIdempotencyKey(admin.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        admin.setStatus("STARTED");
        return adminRepository.save(admin);
    }
}

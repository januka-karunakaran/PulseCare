package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuSafetyChecklist;
import com.hospital.backend.repository.IcuSafetyChecklistRepository;
import com.hospital.backend.service.IcuSafetyChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IcuSafetyChecklistServiceImpl implements IcuSafetyChecklistService {

    private final IcuSafetyChecklistRepository repository;

    @Override
    public IcuSafetyChecklist attestChecklist(String encounterId, String bundleName, String policyVersion, List<String> items, String actorId) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Checklist items must be explicitly attested");
        }
        return repository.save(IcuSafetyChecklist.builder()
                .encounterId(encounterId)
                .bundleName(bundleName)
                .policyVersion(policyVersion)
                .attestedItems(items)
                .signedBy(actorId)
                .signedAt(Instant.now())
                .build());
    }
}

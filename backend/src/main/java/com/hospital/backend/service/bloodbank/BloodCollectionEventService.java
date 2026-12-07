package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodCollectionEvent;
import com.hospital.backend.repository.bloodbank.BloodCollectionEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodCollectionEventService {
    private final BloodCollectionEventRepository collectionRepository;

    public BloodCollectionEvent recordCollection(BloodCollectionEvent event) {
        if (event.getConsentRef() == null || event.getConsentRef().isBlank() ||
            event.getSignedBy() == null || event.getSignedBy().isBlank()) {
            throw new IllegalArgumentException("Consent reference and staff signature are required");
        }
        event.setStatus("PENDING_SCREENING");
        event.setImmutable(true);
        return collectionRepository.save(event);
    }
}

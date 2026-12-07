package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingPrepScreening;
import com.hospital.backend.repository.ImagingPrepScreeningRepository;
import com.hospital.backend.service.ImagingPrepScreeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ImagingPrepScreeningServiceImpl implements ImagingPrepScreeningService {

    private final ImagingPrepScreeningRepository repository;

    @Override
    public ImagingPrepScreening recordScreening(String orderId, boolean pregnancyScreened, boolean implantScreened,
                                                boolean contrastAllergyScreened, String consentDocRef, String actorId) {
        if (consentDocRef == null || consentDocRef.isBlank()) {
            throw new IllegalArgumentException("Consent document reference is required");
        }
        return repository.save(ImagingPrepScreening.builder()
                .orderId(orderId)
                .pregnancyScreened(pregnancyScreened)
                .implantScreened(implantScreened)
                .contrastAllergyScreened(contrastAllergyScreened)
                .consentDocumentRef(consentDocRef)
                .documentedBy(actorId)
                .documentedAt(Instant.now())
                .build());
    }
}

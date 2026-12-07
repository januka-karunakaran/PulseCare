package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingContrastEvent;
import com.hospital.backend.repository.ImagingContrastEventRepository;
import com.hospital.backend.service.ImagingContrastService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ImagingContrastServiceImpl implements ImagingContrastService {

    private final ImagingContrastEventRepository repository;

    @Override
    public ImagingContrastEvent recordContrast(String orderId, String agent, String volumeMl, boolean allergyAndConsentVerified, String actorId) {
        if (!allergyAndConsentVerified) {
            throw new IllegalStateException("Allergy and consent review must be verified before contrast documentation");
        }
        return repository.save(ImagingContrastEvent.builder()
                .orderId(orderId)
                .contrastAgent(agent)
                .volumeMl(volumeMl)
                .allergyAndConsentVerified(true)
                .documentedBy(actorId)
                .documentedAt(Instant.now())
                .build());
    }
}

package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuFamilyCommunication;
import com.hospital.backend.repository.IcuFamilyCommunicationRepository;
import com.hospital.backend.service.IcuFamilyCommunicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuFamilyCommunicationServiceImpl implements IcuFamilyCommunicationService {

    private final IcuFamilyCommunicationRepository repository;

    @Override
    public IcuFamilyCommunication recordUpdate(String encounterId, boolean consentVerified, String recipientRelationship, String summaryNote, String actorId) {
        if (!consentVerified) {
            throw new IllegalStateException("Consent/release permission must be verified before family update");
        }
        return repository.save(IcuFamilyCommunication.builder()
                .encounterId(encounterId)
                .consentVerified(true)
                .recipientRelationship(recipientRelationship)
                .summaryNote(summaryNote)
                .communicatedBy(actorId)
                .communicatedAt(Instant.now())
                .build());
    }
}

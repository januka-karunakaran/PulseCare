package com.hospital.backend.service;

import com.hospital.backend.model.IcuFamilyCommunication;

public interface IcuFamilyCommunicationService {
    IcuFamilyCommunication recordUpdate(String encounterId, boolean consentVerified, String recipientRelationship, String summaryNote, String actorId);
}

package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportHandoverRecord;
import com.hospital.backend.repository.transport.TransportHandoverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransportHandoverService {
    private final TransportHandoverRepository handoverRepository;

    public TransportHandoverRecord completeHandover(TransportHandoverRecord record) {
        if (!record.isPatientIdentityVerified() ||
            record.getCrewSignedBy() == null || record.getCrewSignedBy().isBlank() ||
            record.getReceivingClinicianSignedBy() == null || record.getReceivingClinicianSignedBy().isBlank()) {
            throw new IllegalStateException("Verified patient identity and dual handover signatures required");
        }
        record.setImmutable(true);
        return handoverRepository.save(record);
    }
}

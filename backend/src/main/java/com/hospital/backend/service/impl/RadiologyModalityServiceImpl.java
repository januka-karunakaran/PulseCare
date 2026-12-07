package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyModality;
import com.hospital.backend.repository.RadiologyModalityRepository;
import com.hospital.backend.service.RadiologyModalityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RadiologyModalityServiceImpl implements RadiologyModalityService {

    private final RadiologyModalityRepository repository;

    @Override
    public RadiologyModality registerModality(String siteId, String roomCode, String modalityType) {
        if (repository.existsBySiteIdAndRoomCode(siteId, roomCode)) {
            throw new IllegalArgumentException("Radiology room already exists: " + roomCode);
        }
        return repository.save(RadiologyModality.builder()
                .siteId(siteId)
                .roomCode(roomCode)
                .modalityType(modalityType)
                .status("AVAILABLE")
                .build());
    }

    @Override
    public boolean isModalityAvailable(String modalityId) {
        return repository.findById(modalityId).map(m -> "AVAILABLE".equals(m.getStatus())).orElse(false);
    }
}

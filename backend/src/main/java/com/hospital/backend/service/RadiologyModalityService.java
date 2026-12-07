package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyModality;

public interface RadiologyModalityService {
    RadiologyModality registerModality(String siteId, String roomCode, String modalityType);
    boolean isModalityAvailable(String modalityId);
}

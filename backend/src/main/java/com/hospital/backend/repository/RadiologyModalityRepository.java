package com.hospital.backend.repository;

import com.hospital.backend.model.RadiologyModality;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RadiologyModalityRepository extends MongoRepository<RadiologyModality, String> {
    boolean existsBySiteIdAndRoomCode(String siteId, String roomCode);
}

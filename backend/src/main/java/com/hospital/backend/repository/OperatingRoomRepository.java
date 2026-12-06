package com.hospital.backend.repository;

import com.hospital.backend.enums.OperatingRoomStatus;
import com.hospital.backend.model.OperatingRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface OperatingRoomRepository extends MongoRepository<OperatingRoom, String> {
    boolean existsBySiteIdAndRoomCode(String siteId, String roomCode);
    Optional<OperatingRoom> findBySiteIdAndRoomCode(String siteId, String roomCode);
    Page<OperatingRoom> findByStatus(OperatingRoomStatus status, Pageable pageable);
    Page<OperatingRoom> findBySiteId(String siteId, Pageable pageable);
}

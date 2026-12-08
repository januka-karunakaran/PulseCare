package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportCrewShift;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TransportCrewShiftRepository extends MongoRepository<TransportCrewShift, String> {
    List<TransportCrewShift> findByStaffIdAndStatus(String staffId, String status);
}

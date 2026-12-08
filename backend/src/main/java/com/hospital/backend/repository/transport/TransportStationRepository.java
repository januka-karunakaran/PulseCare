package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportStation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TransportStationRepository extends MongoRepository<TransportStation, String> {
    List<TransportStation> findByFacilityId(String facilityId);
    Optional<TransportStation> findByStationCode(String stationCode);
}

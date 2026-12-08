package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AmbulanceVehicleRepository extends MongoRepository<AmbulanceVehicle, String> {
    Optional<AmbulanceVehicle> findByVehicleCode(String vehicleCode);
    List<AmbulanceVehicle> findByFacilityIdAndStatus(String facilityId, String status);
}

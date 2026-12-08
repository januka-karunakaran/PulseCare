package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.VehicleInspectionRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VehicleInspectionRepository extends MongoRepository<VehicleInspectionRecord, String> {
    List<VehicleInspectionRecord> findByVehicleCode(String vehicleCode);
}

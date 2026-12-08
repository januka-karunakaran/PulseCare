package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import com.hospital.backend.model.transport.VehicleInspectionRecord;
import com.hospital.backend.repository.transport.AmbulanceVehicleRepository;
import com.hospital.backend.repository.transport.VehicleInspectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehicleReadinessService {
    private final VehicleInspectionRepository inspectionRepository;
    private final AmbulanceVehicleRepository vehicleRepository;

    public AmbulanceVehicle recordInspectionAndUpdateReadiness(VehicleInspectionRecord record) {
        if (record.getInspectedBy() == null || record.getInspectedBy().isBlank()) {
            throw new IllegalArgumentException("Authorized inspector signature required");
        }
        record.setImmutable(true);
        inspectionRepository.save(record);

        AmbulanceVehicle vehicle = vehicleRepository.findByVehicleCode(record.getVehicleCode())
            .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + record.getVehicleCode()));
        if (record.isPassed() && !record.isCriticalDefectFound()) {
            vehicle.setStatus("AVAILABLE");
        } else {
            vehicle.setStatus("QUARANTINED_DEFECT");
        }
        return vehicleRepository.save(vehicle);
    }
}

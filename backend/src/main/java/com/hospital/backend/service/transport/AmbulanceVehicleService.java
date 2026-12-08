package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import com.hospital.backend.repository.transport.AmbulanceVehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AmbulanceVehicleService {
    private final AmbulanceVehicleRepository vehicleRepository;

    public AmbulanceVehicle registerVehicle(AmbulanceVehicle vehicle) {
        if (vehicleRepository.findByVehicleCode(vehicle.getVehicleCode()).isPresent()) {
            throw new IllegalStateException("Duplicate vehicle code: " + vehicle.getVehicleCode());
        }
        vehicle.setStatus("OUT_OF_SERVICE");
        return vehicleRepository.save(vehicle);
    }
}

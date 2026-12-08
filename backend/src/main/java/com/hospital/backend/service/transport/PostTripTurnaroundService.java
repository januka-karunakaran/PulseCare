package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import com.hospital.backend.repository.transport.AmbulanceVehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostTripTurnaroundService {
    private final AmbulanceVehicleRepository vehicleRepository;

    public AmbulanceVehicle completeTurnaround(String vehicleCode, boolean decontaminationCompleted, String signedBy) {
        if (!decontaminationCompleted || signedBy == null || signedBy.isBlank()) {
            throw new IllegalStateException("Mandated decontamination and staff signoff required before vehicle ready");
        }
        AmbulanceVehicle v = vehicleRepository.findByVehicleCode(vehicleCode)
            .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleCode));
        v.setStatus("AVAILABLE");
        return vehicleRepository.save(v);
    }
}

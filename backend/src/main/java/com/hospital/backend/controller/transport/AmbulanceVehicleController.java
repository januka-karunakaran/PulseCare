package com.hospital.backend.controller.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import com.hospital.backend.service.transport.AmbulanceVehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transport/vehicles")
@RequiredArgsConstructor
public class AmbulanceVehicleController {
    private final AmbulanceVehicleService vehicleService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','FLEET_MANAGER')")
    public ResponseEntity<AmbulanceVehicle> register(@RequestBody AmbulanceVehicle vehicle) {
        return ResponseEntity.ok(vehicleService.registerVehicle(vehicle));
    }
}

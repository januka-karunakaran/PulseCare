package com.hospital.backend.controller.transport;

import com.hospital.backend.model.transport.TransportStation;
import com.hospital.backend.service.transport.TransportStationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transport/stations")
@RequiredArgsConstructor
public class TransportStationController {
    private final TransportStationService stationService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TransportStation> create(@RequestBody TransportStation station) {
        return ResponseEntity.ok(stationService.createStation(station));
    }

    @GetMapping("/facility/{facilityId}")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER','FLEET_MANAGER')")
    public ResponseEntity<List<TransportStation>> list(@PathVariable String facilityId) {
        return ResponseEntity.ok(stationService.listByFacility(facilityId));
    }
}

package com.hospital.backend.controller.supplychain;

import com.hospital.backend.enums.supplychain.LocationType;
import com.hospital.backend.model.supplychain.StockLocation;
import com.hospital.backend.service.supplychain.StockLocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/locations")
@RequiredArgsConstructor
public class StockLocationController {

    private final StockLocationService locationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<StockLocation>> listLocations(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) LocationType locationType,
            @RequestParam(required = false) String department) {
        return ResponseEntity.ok(locationService.listLocations(facilityId, locationType, department));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StockLocation> createLocation(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestBody StockLocation request) {
        return ResponseEntity.ok(locationService.createLocation(facilityId, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StockLocation> updateStatus(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @PathVariable String id,
            @RequestParam boolean active) {
        return ResponseEntity.ok(locationService.updateStatus(facilityId, id, active));
    }
}

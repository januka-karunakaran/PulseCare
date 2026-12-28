package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.supplychain.LocationType;
import com.hospital.backend.model.supplychain.StockLocation;
import com.hospital.backend.repository.supplychain.StockLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StockLocationService {

    private final StockLocationRepository locationRepository;

    public StockLocation createLocation(String facilityId, StockLocation req) {
        String tenant = normalizeFacility(facilityId);
        if (req.getCode() == null || req.getCode().isBlank() || req.getName() == null || req.getName().isBlank()) {
            throw new IllegalArgumentException("Location code and name are required");
        }
        if (req.getLocationType() == null) {
            throw new IllegalArgumentException("Location type is required");
        }
        String code = req.getCode().trim().toUpperCase(Locale.ROOT);
        if (locationRepository.findByFacilityIdAndCode(tenant, code).isPresent()) {
            throw new IllegalStateException("Duplicate location code: " + code);
        }
        if (req.getParentLocationId() != null && !req.getParentLocationId().isBlank()) {
            StockLocation parent = getLocation(tenant, req.getParentLocationId());
            if (!parent.isActive()) {
                throw new IllegalStateException("Parent location is inactive");
            }
        }
        Instant now = Instant.now();
        return locationRepository.save(StockLocation.builder()
                .facilityId(tenant)
                .code(code)
                .name(req.getName().trim())
                .locationType(req.getLocationType())
                .department(req.getDepartment())
                .parentLocationId(req.getParentLocationId())
                .allowedRoles(req.getAllowedRoles() != null ? req.getAllowedRoles() : List.of("ADMIN"))
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public StockLocation updateStatus(String facilityId, String locationId, boolean active) {
        StockLocation existing = getLocation(facilityId, locationId);
        existing.setActive(active);
        existing.setUpdatedAt(Instant.now());
        return locationRepository.save(existing);
    }

    public StockLocation getLocation(String facilityId, String locationId) {
        String tenant = normalizeFacility(facilityId);
        StockLocation location = locationRepository.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Stock location not found: " + locationId));
        if (!tenant.equals(location.getFacilityId())) {
            throw new IllegalStateException("Cross-facility stock location access denied");
        }
        return location;
    }

    public List<StockLocation> listLocations(String facilityId, LocationType locationType, String department) {
        String tenant = normalizeFacility(facilityId);
        if (locationType != null) {
            return locationRepository.findByFacilityIdAndLocationTypeOrderByNameAsc(tenant, locationType);
        }
        if (department != null && !department.isBlank()) {
            return locationRepository.findByFacilityIdAndDepartmentOrderByNameAsc(tenant, department.trim());
        }
        return locationRepository.findByFacilityIdOrderByNameAsc(tenant);
    }

    public void assertLocationAccess(String facilityId, String locationId, String actorRole) {
        StockLocation location = getLocation(facilityId, locationId);
        if (!location.isActive()) {
            throw new IllegalStateException("Stock location is inactive: " + location.getCode());
        }
        if ("ADMIN".equalsIgnoreCase(actorRole)) {
            return;
        }
        boolean allowed = location.getAllowedRoles() != null && location.getAllowedRoles().stream()
                .anyMatch(r -> r.equalsIgnoreCase(actorRole));
        if (!allowed) {
            throw new SecurityException("Role " + actorRole + " is not authorized for location " + location.getCode());
        }
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

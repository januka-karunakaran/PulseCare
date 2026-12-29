package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.LocationType;
import com.hospital.backend.model.supplychain.StockLocation;
import com.hospital.backend.repository.supplychain.StockLocationRepository;
import com.hospital.backend.service.supplychain.StockLocationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockLocationServiceTest {

    @Mock
    private StockLocationRepository locationRepository;

    @InjectMocks
    private StockLocationService locationService;

    @Test
    void enforcesRoleBasedLocationPermissions() {
        StockLocation pharmacyStore = StockLocation.builder()
                .id("loc-pharm")
                .facilityId("FAC-1")
                .code("PHARM-MAIN")
                .name("Main Pharmacy Store")
                .locationType(LocationType.PHARMACY_STORE)
                .allowedRoles(List.of("ADMIN", "PHARMACIST"))
                .active(true)
                .build();

        when(locationRepository.findById("loc-pharm")).thenReturn(Optional.of(pharmacyStore));

        assertDoesNotThrow(() -> locationService.assertLocationAccess("FAC-1", "loc-pharm", "PHARMACIST"));
        assertThrows(SecurityException.class, () -> locationService.assertLocationAccess("FAC-1", "loc-pharm", "LAB_TECH"));
        assertDoesNotThrow(() -> locationService.assertLocationAccess("FAC-1", "loc-pharm", "ADMIN"));
    }
}

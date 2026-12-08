package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import com.hospital.backend.model.transport.VehicleInspectionRecord;
import com.hospital.backend.repository.transport.AmbulanceVehicleRepository;
import com.hospital.backend.repository.transport.VehicleInspectionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleReadinessServiceTest {
    @Mock
    private VehicleInspectionRepository inspectionRepository;
    @Mock
    private AmbulanceVehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleReadinessService service;

    @Test
    void blocksAvailabilityOnCriticalDefect() {
        AmbulanceVehicle v = new AmbulanceVehicle();
        v.setVehicleCode("AMB-1");
        when(vehicleRepository.findByVehicleCode("AMB-1")).thenReturn(Optional.of(v));
        when(vehicleRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        VehicleInspectionRecord rec = new VehicleInspectionRecord();
        rec.setVehicleCode("AMB-1");
        rec.setInspectedBy("FLEET-1");
        rec.setPassed(true);
        rec.setCriticalDefectFound(true);

        AmbulanceVehicle updated = service.recordInspectionAndUpdateReadiness(rec);
        assertEquals("QUARANTINED_DEFECT", updated.getStatus());
    }
}

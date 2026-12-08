package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceVehicle;
import com.hospital.backend.repository.transport.AmbulanceVehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AmbulanceVehicleServiceTest {
    @Mock
    private AmbulanceVehicleRepository vehicleRepository;

    @InjectMocks
    private AmbulanceVehicleService service;

    @Test
    void forcesOutOfServiceOnRegisterAndBlocksDuplicates() {
        AmbulanceVehicle existing = new AmbulanceVehicle();
        existing.setVehicleCode("AMB-1");
        when(vehicleRepository.findByVehicleCode("AMB-1")).thenReturn(Optional.of(existing));
        assertThrows(IllegalStateException.class, () -> service.registerVehicle(existing));

        AmbulanceVehicle fresh = new AmbulanceVehicle();
        fresh.setVehicleCode("AMB-2");
        fresh.setStatus("AVAILABLE");
        when(vehicleRepository.findByVehicleCode("AMB-2")).thenReturn(Optional.empty());
        when(vehicleRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("OUT_OF_SERVICE", service.registerVehicle(fresh).getStatus());
    }
}

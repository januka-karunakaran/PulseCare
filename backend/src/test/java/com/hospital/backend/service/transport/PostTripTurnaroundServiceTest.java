package com.hospital.backend.service.transport;

import com.hospital.backend.repository.transport.AmbulanceVehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class PostTripTurnaroundServiceTest {
    @Mock
    private AmbulanceVehicleRepository vehicleRepository;

    @InjectMocks
    private PostTripTurnaroundService service;

    @Test
    void blocksReadyTransitionWithoutDecontamination() {
        assertThrows(IllegalStateException.class,
            () -> service.completeTurnaround("AMB-1", false, "STAFF-1"));
    }
}

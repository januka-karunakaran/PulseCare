package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportStation;
import com.hospital.backend.repository.transport.TransportStationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportStationServiceTest {
    @Mock
    private TransportStationRepository stationRepository;

    @InjectMocks
    private TransportStationService service;

    @Test
    void deniesCrossFacilityStationAccess() {
        TransportStation st = new TransportStation();
        st.setStationCode("ST-1");
        st.setFacilityId("FAC-1");
        when(stationRepository.findByStationCode("ST-1")).thenReturn(Optional.of(st));

        assertThrows(SecurityException.class, () -> service.getScoped("ST-1", "FAC-2"));
    }
}

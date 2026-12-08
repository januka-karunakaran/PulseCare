package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.PrehospitalObservation;
import com.hospital.backend.repository.transport.PrehospitalObservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrehospitalObservationServiceTest {
    @Mock
    private PrehospitalObservationRepository observationRepository;

    @InjectMocks
    private PrehospitalObservationService service;

    @Test
    void enforcesManualNotLiveProvenance() {
        PrehospitalObservation obs = new PrehospitalObservation();
        obs.setProvenance("LIVE_ECG");
        when(observationRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("MANUAL_NOT_LIVE", service.record(obs).getProvenance());
    }
}

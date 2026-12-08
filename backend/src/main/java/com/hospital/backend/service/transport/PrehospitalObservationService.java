package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.PrehospitalObservation;
import com.hospital.backend.repository.transport.PrehospitalObservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PrehospitalObservationService {
    private final PrehospitalObservationRepository observationRepository;

    public PrehospitalObservation record(PrehospitalObservation obs) {
        obs.setProvenance("MANUAL_NOT_LIVE");
        return observationRepository.save(obs);
    }
}

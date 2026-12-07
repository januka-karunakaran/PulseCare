package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodTransportCustody;
import com.hospital.backend.repository.bloodbank.BloodTransportCustodyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodTransportCustodyService {
    private final BloodTransportCustodyRepository custodyRepository;

    public BloodTransportCustody dispatch(BloodTransportCustody custody) {
        custody.setTransportConditionProvenance("MANUAL_NOT_LIVE");
        custody.setStatus("IN_TRANSIT");
        return custodyRepository.save(custody);
    }
}

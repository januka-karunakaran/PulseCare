package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportStation;
import com.hospital.backend.repository.transport.TransportStationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransportStationService {
    private final TransportStationRepository stationRepository;

    public TransportStation createStation(TransportStation station) {
        return stationRepository.save(station);
    }

    public TransportStation getScoped(String stationCode, String callerFacilityId) {
        TransportStation station = stationRepository.findByStationCode(stationCode)
            .orElseThrow(() -> new IllegalArgumentException("Station not found: " + stationCode));
        if (!station.getFacilityId().equals(callerFacilityId)) {
            throw new SecurityException("Cross-facility transport station access denied");
        }
        return station;
    }

    public List<TransportStation> listByFacility(String facilityId) {
        return stationRepository.findByFacilityId(facilityId);
    }
}

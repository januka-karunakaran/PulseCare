package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceDispatch;
import com.hospital.backend.repository.transport.AmbulanceDispatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DispatchStateMachineService {
    private static final Map<String, Set<String>> ALLOWED = Map.of(
        "APPROVED", Set.of("ACCEPTED", "CANCELLED"),
        "ACCEPTED", Set.of("EN_ROUTE", "CANCELLED"),
        "EN_ROUTE", Set.of("ARRIVED", "DIVERTED"),
        "ARRIVED", Set.of("PATIENT_BOARDED"),
        "PATIENT_BOARDED", Set.of("AT_RECEIVING"),
        "AT_RECEIVING", Set.of("HANDOVER_DONE"),
        "HANDOVER_DONE", Set.of("COMPLETED")
    );

    private final AmbulanceDispatchRepository dispatchRepository;

    public AmbulanceDispatch transition(String dispatchNumber, String targetStatus) {
        AmbulanceDispatch d = dispatchRepository.findByDispatchNumber(dispatchNumber)
            .orElseThrow(() -> new IllegalArgumentException("Dispatch not found: " + dispatchNumber));
        Set<String> next = ALLOWED.getOrDefault(d.getStatus(), Set.of());
        if (!next.contains(targetStatus)) {
            throw new IllegalStateException("Illegal dispatch transition: " + d.getStatus() + " -> " + targetStatus);
        }
        d.setStatus(targetStatus);
        return dispatchRepository.save(d);
    }
}

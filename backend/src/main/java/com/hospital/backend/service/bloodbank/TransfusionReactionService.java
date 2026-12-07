package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionReactionIncident;
import com.hospital.backend.repository.bloodbank.TransfusionReactionIncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransfusionReactionService {
    private final TransfusionReactionIncidentRepository incidentRepository;

    public TransfusionReactionIncident reportReaction(TransfusionReactionIncident incident) {
        incident.setStatus("OPEN_ESCALATED");
        return incidentRepository.save(incident);
    }
}

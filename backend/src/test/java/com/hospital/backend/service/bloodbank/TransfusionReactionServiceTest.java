package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionReactionIncident;
import com.hospital.backend.repository.bloodbank.TransfusionReactionIncidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransfusionReactionServiceTest {
    @Mock
    private TransfusionReactionIncidentRepository incidentRepository;

    @InjectMocks
    private TransfusionReactionService service;

    @Test
    void setsOpenEscalatedStatusOnReport() {
        TransfusionReactionIncident inc = new TransfusionReactionIncident();
        inc.setUnitBarcode("U-1");
        when(incidentRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("OPEN_ESCALATED", service.reportReaction(inc).getStatus());
    }
}

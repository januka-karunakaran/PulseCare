package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.PretransfusionImmunohematology;
import com.hospital.backend.repository.bloodbank.PretransfusionImmunohematologyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PretransfusionImmunohematologyServiceTest {
    @Mock
    private PretransfusionImmunohematologyRepository repository;

    @InjectMocks
    private PretransfusionImmunohematologyService service;

    @Test
    void blocksCrossmatchWhenDiscrepancyOrUnverified() {
        PretransfusionImmunohematology hold = new PretransfusionImmunohematology();
        hold.setSpecimenId("SPEC-1");
        hold.setStatus("DISCREPANCY_HOLD");
        hold.setSpecialistSignedBy("SPEC-TECH");
        when(repository.findBySpecimenId("SPEC-1")).thenReturn(Optional.of(hold));

        assertFalse(service.isClearedForCrossmatch("SPEC-1"));
    }
}

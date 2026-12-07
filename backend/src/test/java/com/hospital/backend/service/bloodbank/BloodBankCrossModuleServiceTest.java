package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionRequest;
import com.hospital.backend.repository.bloodbank.TransfusionRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class BloodBankCrossModuleServiceTest {
    @Mock
    private TransfusionRequestRepository requestRepository;

    @InjectMocks
    private BloodBankCrossModuleService service;

    @Test
    void rejectsUnsupportedClinicalContext() {
        assertThrows(IllegalArgumentException.class,
            () -> service.createContextLinkedRequest(new TransfusionRequest(), "UNKNOWN"));
    }
}

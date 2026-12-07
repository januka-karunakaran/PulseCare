package com.hospital.backend.service.bloodbank;

import com.hospital.backend.repository.bloodbank.TransfusionRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TransfusionRequestServiceTest {
    @Mock
    private TransfusionRequestRepository requestRepository;

    @InjectMocks
    private TransfusionRequestService service;

    @Test
    void enforcesPatientIdorGuard() {
        assertThrows(SecurityException.class, () -> service.getForPatient("PAT-1", "PAT-2", false));
    }
}

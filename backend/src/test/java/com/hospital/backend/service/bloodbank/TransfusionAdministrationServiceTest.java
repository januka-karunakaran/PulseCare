package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionAdministration;
import com.hospital.backend.repository.bloodbank.TransfusionAdministrationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransfusionAdministrationServiceTest {
    @Mock
    private TransfusionAdministrationRepository adminRepository;

    @InjectMocks
    private TransfusionAdministrationService service;

    @Test
    void repeatedPostReturnsExistingWithoutDuplicate() {
        TransfusionAdministration existing = new TransfusionAdministration();
        existing.setId("ADM-1");
        existing.setIdempotencyKey("idem-1");
        when(adminRepository.findByIdempotencyKey("idem-1")).thenReturn(Optional.of(existing));

        TransfusionAdministration req = new TransfusionAdministration();
        req.setIdempotencyKey("idem-1");
        TransfusionAdministration result = service.startAdministration(req);

        assertEquals("ADM-1", result.getId());
        verify(adminRepository, never()).save(req);
    }
}

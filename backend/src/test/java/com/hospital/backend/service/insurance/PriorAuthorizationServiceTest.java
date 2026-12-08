package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PriorAuthorizationRequest;
import com.hospital.backend.repository.insurance.PriorAuthorizationRepository;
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
class PriorAuthorizationServiceTest {
    @Mock
    private PriorAuthorizationRepository repository;

    @InjectMocks
    private PriorAuthorizationService service;

    @Test
    void preventsDuplicatePreauthWithIdempotencyKey() {
        PriorAuthorizationRequest existing = new PriorAuthorizationRequest();
        existing.setId("PA-1");
        existing.setIdempotencyKey("pa-idem-1");
        when(repository.findByIdempotencyKey("pa-idem-1")).thenReturn(Optional.of(existing));

        PriorAuthorizationRequest req = new PriorAuthorizationRequest();
        req.setIdempotencyKey("pa-idem-1");
        assertEquals("PA-1", service.submit(req).getId());
        verify(repository, never()).save(req);
    }
}

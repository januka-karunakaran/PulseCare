package com.hospital.backend.service;

import com.hospital.backend.model.EdArrivalRegistration;
import com.hospital.backend.repository.EdArrivalRegistrationRepository;
import com.hospital.backend.service.impl.EdArrivalServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdArrivalServiceTest {

    @Mock
    private EdArrivalRegistrationRepository repository;

    @InjectMocks
    private EdArrivalServiceImpl service;

    @Test
    void registerArrival_idempotentOnKey() {
        EdArrivalRegistration existing = EdArrivalRegistration.builder().id("a1").visitId("v1").build();
        when(repository.findByIdempotencyKey("k1")).thenReturn(Optional.of(existing));

        EdArrivalRegistration res = service.registerArrival("v1", "AMBULANCE", true, "k1", "desk1");
        assertEquals("a1", res.getId());
        verify(repository, never()).save(any());
    }
}

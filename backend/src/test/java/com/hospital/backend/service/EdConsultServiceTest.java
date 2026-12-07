package com.hospital.backend.service;

import com.hospital.backend.model.EdConsultRequest;
import com.hospital.backend.repository.EdConsultRequestRepository;
import com.hospital.backend.service.impl.EdConsultServiceImpl;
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
class EdConsultServiceTest {

    @Mock
    private EdConsultRequestRepository repository;

    @InjectMocks
    private EdConsultServiceImpl service;

    @Test
    void acceptConsult_idempotentWhenAlreadyAccepted() {
        EdConsultRequest existing = EdConsultRequest.builder().id("c1").status("ACCEPTED").build();
        when(repository.findById("c1")).thenReturn(Optional.of(existing));
        EdConsultRequest res = service.acceptConsult("c1", "spec1");
        assertEquals("ACCEPTED", res.getStatus());
        verify(repository, never()).save(any());
    }
}

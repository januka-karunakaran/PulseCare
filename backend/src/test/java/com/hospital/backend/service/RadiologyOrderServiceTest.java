package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyOrder;
import com.hospital.backend.repository.RadiologyOrderRepository;
import com.hospital.backend.service.impl.RadiologyOrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RadiologyOrderServiceTest {

    @Mock
    private RadiologyOrderRepository repository;

    @InjectMocks
    private RadiologyOrderServiceImpl service;

    @Test
    void getOrderForActor_blocksPatientIdor() {
        RadiologyOrder order = RadiologyOrder.builder().id("o1").patientId("p1").build();
        when(repository.findById("o1")).thenReturn(Optional.of(order));
        assertThrows(AccessDeniedException.class, () -> service.getOrderForActor("o1", "p2", false));
    }

    @Test
    void cancelOrder_blocksPerformedOrder() {
        RadiologyOrder order = RadiologyOrder.builder().id("o1").status("PERFORMED").build();
        when(repository.findById("o1")).thenReturn(Optional.of(order));
        assertThrows(IllegalStateException.class, () -> service.cancelOrder("o1", "duplicate", "doc1"));
    }
}

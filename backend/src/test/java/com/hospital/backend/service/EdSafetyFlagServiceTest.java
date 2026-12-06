package com.hospital.backend.service;

import com.hospital.backend.model.EdSafetyFlag;
import com.hospital.backend.repository.EdSafetyFlagRepository;
import com.hospital.backend.service.impl.EdSafetyFlagServiceImpl;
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
class EdSafetyFlagServiceTest {

    @Mock
    private EdSafetyFlagRepository repository;

    @InjectMocks
    private EdSafetyFlagServiceImpl service;

    @Test
    void closeFlag_setsClosedByAndTimestamp() {
        EdSafetyFlag f = EdSafetyFlag.builder().id("f1").closed(false).build();
        when(repository.findById("f1")).thenReturn(Optional.of(f));
        when(repository.save(any(EdSafetyFlag.class))).thenAnswer(inv -> inv.getArgument(0));
        EdSafetyFlag closed = service.closeFlag("f1", "doc1");
        assertTrue(closed.isClosed());
        assertEquals("doc1", closed.getClosedBy());
    }
}

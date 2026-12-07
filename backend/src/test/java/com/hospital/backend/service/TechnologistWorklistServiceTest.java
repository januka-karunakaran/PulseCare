package com.hospital.backend.service;

import com.hospital.backend.model.PerformedImagingExam;
import com.hospital.backend.repository.PerformedImagingExamRepository;
import com.hospital.backend.service.impl.TechnologistWorklistServiceImpl;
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
class TechnologistWorklistServiceTest {

    @Mock
    private PerformedImagingExamRepository repository;

    @InjectMocks
    private TechnologistWorklistServiceImpl service;

    @Test
    void markPerformed_idempotentOnOrderId() {
        PerformedImagingExam existing = PerformedImagingExam.builder().id("ex1").status("PERFORMED").build();
        when(repository.findByOrderId("o1")).thenReturn(Optional.of(existing));
        PerformedImagingExam res = service.markPerformed("o1", "done", "tech1");
        assertEquals("ex1", res.getId());
        verify(repository, never()).save(any());
    }
}

package com.hospital.backend.service;

import com.hospital.backend.repository.ImagingProcedureRepository;
import com.hospital.backend.service.impl.ImagingProcedureServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImagingProcedureServiceTest {

    @Mock
    private ImagingProcedureRepository repository;

    @InjectMocks
    private ImagingProcedureServiceImpl service;

    @Test
    void createProcedure_rejectsDuplicateExamCode() {
        when(repository.existsByExamCode("CT-HEAD")).thenReturn(true);
        assertThrows(IllegalArgumentException.class,
                () -> service.createProcedure("CT-HEAD", "CT Head", "CT", 20, false, "RAD-101"));
    }
}

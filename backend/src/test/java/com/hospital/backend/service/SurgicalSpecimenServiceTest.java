package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalSpecimenCustody;
import com.hospital.backend.repository.SurgicalSpecimenCustodyRepository;
import com.hospital.backend.service.impl.SurgicalSpecimenServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurgicalSpecimenServiceTest {

    @Mock
    private SurgicalSpecimenCustodyRepository repository;

    @InjectMocks
    private SurgicalSpecimenServiceImpl service;

    @Test
    void collectSpecimen_rejectsDuplicateContainerLabel() {
        when(repository.findByContainerLabelId("LBL-1"))
                .thenReturn(Optional.of(SurgicalSpecimenCustody.builder().id("s1").build()));

        assertThrows(IllegalStateException.class,
                () -> service.collectSpecimen("c1", "p1", "LBL-1", "TISSUE", "nurse1"));
    }
}

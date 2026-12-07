package com.hospital.backend.service;

import com.hospital.backend.repository.ImagingStudyMetadataRepository;
import com.hospital.backend.service.impl.QidoStudyQueryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class QidoStudyQueryServiceTest {

    @Mock
    private ImagingStudyMetadataRepository repository;

    @InjectMocks
    private QidoStudyQueryServiceImpl service;

    @Test
    void searchStudies_requiresPatientId() {
        assertThrows(IllegalArgumentException.class, () -> service.searchStudies("", PageRequest.of(0, 10)));
    }
}

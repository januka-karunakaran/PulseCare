package com.hospital.backend.service;

import com.hospital.backend.repository.ImagingStudyMetadataRepository;
import com.hospital.backend.service.impl.ImagingStudyServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImagingStudyServiceTest {

    @Mock
    private ImagingStudyMetadataRepository repository;

    @InjectMocks
    private ImagingStudyServiceImpl service;

    @Test
    void registerStudy_rejectsInvalidDicomUid() {
        assertThrows(IllegalArgumentException.class,
                () -> service.registerStudy("ACC-1", "invalid-uid", "o1", "p1", 1, 10));
    }
}

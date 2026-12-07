package com.hospital.backend.service;

import com.hospital.backend.model.ImagingStudyMetadata;
import com.hospital.backend.repository.ImagingStudyMetadataRepository;
import com.hospital.backend.service.impl.WadoRetrievalServiceImpl;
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
class WadoRetrievalServiceTest {

    @Mock
    private ImagingStudyMetadataRepository repository;

    @InjectMocks
    private WadoRetrievalServiceImpl service;

    @Test
    void retrieveAuthorizedStudyMetadata_blocksUnauthorizedPatient() {
        ImagingStudyMetadata study = ImagingStudyMetadata.builder().studyInstanceUid("1.2.3").patientId("p1").build();
        when(repository.findByStudyInstanceUid("1.2.3")).thenReturn(Optional.of(study));
        assertThrows(AccessDeniedException.class, () -> service.retrieveAuthorizedStudyMetadata("1.2.3", "p2", false));
    }
}

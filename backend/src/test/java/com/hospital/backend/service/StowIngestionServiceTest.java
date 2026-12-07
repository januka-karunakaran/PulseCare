package com.hospital.backend.service;

import com.hospital.backend.service.impl.StowIngestionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StowIngestionServiceTest {

    @Mock
    private DicomWebAdapter dicomWebAdapter;
    @Mock
    private ImagingStudyService imagingStudyService;

    @InjectMocks
    private StowIngestionServiceImpl service;

    @Test
    void ingestStudyMetadata_disabledByDefaultWhenPacsNotConfigured() {
        when(dicomWebAdapter.isConfigured()).thenReturn(false);
        assertThrows(IllegalStateException.class,
                () -> service.ingestStudyMetadata("ACC-1", "1.2.3", "o1", "p1", 1, 10));
    }
}

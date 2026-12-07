package com.hospital.backend.service;

import com.hospital.backend.model.ImagingExposureMetadata;
import com.hospital.backend.repository.ImagingExposureMetadataRepository;
import com.hospital.backend.service.impl.ImagingExposureServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ImagingExposureServiceTest {

    @Mock
    private ImagingExposureMetadataRepository repository;

    @InjectMocks
    private ImagingExposureServiceImpl service;

    @Test
    void recordExposure_setsManualReportedSource() {
        when(repository.save(any(ImagingExposureMetadata.class))).thenAnswer(inv -> inv.getArgument(0));
        ImagingExposureMetadata ex = service.recordExposure("o1", new BigDecimal("2.5"), "mSv", "tech1");
        assertEquals("MANUAL_REPORTED_NOT_LIVE", ex.getDataSource());
    }
}

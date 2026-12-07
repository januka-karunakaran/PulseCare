package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyReport;
import com.hospital.backend.repository.RadiologyReportRepository;
import com.hospital.backend.service.impl.RadiologyReportServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RadiologyReportServiceTest {

    @Mock
    private RadiologyReportRepository repository;

    @InjectMocks
    private RadiologyReportServiceImpl service;

    @Test
    void signFinal_blocksResigningAlreadySignedReport() {
        RadiologyReport r = RadiologyReport.builder().id("r1").status("FINAL_SIGNED").build();
        when(repository.findById("r1")).thenReturn(Optional.of(r));
        assertThrows(IllegalStateException.class, () -> service.signFinal("r1", "rad1"));
    }

    @Test
    void releaseToPatient_blocksUnsignedDraft() {
        RadiologyReport r = RadiologyReport.builder().id("r1").status("DRAFT").build();
        when(repository.findById("r1")).thenReturn(Optional.of(r));
        assertThrows(IllegalStateException.class, () -> service.releaseToPatient("r1", "rad1"));
    }
}

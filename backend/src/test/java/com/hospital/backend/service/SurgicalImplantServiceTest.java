package com.hospital.backend.service;

import com.hospital.backend.model.SurgicalImplantRecord;
import com.hospital.backend.repository.SurgicalImplantRepository;
import com.hospital.backend.service.impl.SurgicalImplantServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SurgicalImplantServiceTest {

    @Mock
    private SurgicalImplantRepository repository;

    @InjectMocks
    private SurgicalImplantServiceImpl service;

    @Test
    void recordImplant_blocksRecalledAndDuplicateSerial() {
        assertThrows(IllegalStateException.class, () -> service.recordImplant(
                "c1", "p1", "UDI-1", "LOT-1", "MedCorp", true, BigDecimal.TEN, "doc1"));

        when(repository.findByUdiOrSerialNumber("UDI-1")).thenReturn(Optional.of(SurgicalImplantRecord.builder().id("i1").build()));
        assertThrows(IllegalStateException.class, () -> service.recordImplant(
                "c1", "p1", "UDI-1", "LOT-1", "MedCorp", false, BigDecimal.TEN, "doc1"));
    }
}

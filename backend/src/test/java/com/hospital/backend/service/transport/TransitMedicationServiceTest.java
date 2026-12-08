package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransitMedicationRecord;
import com.hospital.backend.repository.transport.TransitMedicationRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TransitMedicationServiceTest {
    @Mock
    private TransitMedicationRecordRepository repository;

    @InjectMocks
    private TransitMedicationService service;

    @Test
    void blocksAdministrationWithoutOrderRef() {
        TransitMedicationRecord rec = new TransitMedicationRecord();
        rec.setAdministeredBy("PARAMEDIC-1");
        assertThrows(IllegalStateException.class, () -> service.recordAdministration(rec));
    }
}

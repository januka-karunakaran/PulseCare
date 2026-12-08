package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportHandoverRecord;
import com.hospital.backend.repository.transport.TransportHandoverRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TransportHandoverServiceTest {
    @Mock
    private TransportHandoverRepository handoverRepository;

    @InjectMocks
    private TransportHandoverService service;

    @Test
    void blocksHandoverWithoutDualSignatures() {
        TransportHandoverRecord rec = new TransportHandoverRecord();
        rec.setPatientIdentityVerified(true);
        rec.setCrewSignedBy("CREW-1");
        assertThrows(IllegalStateException.class, () -> service.completeHandover(rec));
    }
}

package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportCrewShift;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportCrewShiftServiceTest {
    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private TransportCrewShiftService service;

    @Test
    void blocksDoubleBookingWhenNoAvailableShift() {
        when(mongoTemplate.findAndModify(any(), any(), any(), eq(TransportCrewShift.class))).thenReturn(null);
        assertThrows(IllegalStateException.class, () -> service.assignShiftAtomically("CREW-1", "DISP-2"));
    }
}

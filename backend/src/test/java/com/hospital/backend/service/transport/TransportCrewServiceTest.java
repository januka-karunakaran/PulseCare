package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportCrewMember;
import com.hospital.backend.repository.transport.TransportCrewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportCrewServiceTest {
    @Mock
    private TransportCrewRepository crewRepository;

    @InjectMocks
    private TransportCrewService service;

    @Test
    void defaultsToNotVerifiedAndBlocksUnverifiedDispatch() {
        TransportCrewMember c = new TransportCrewMember();
        c.setStaffId("CREW-1");
        c.setCredentialStatus("VERIFIED");
        when(crewRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertEquals("NOT_VERIFIED", service.registerCrew(c).getCredentialStatus());
        assertFalse(service.isEligibleForDispatch("CREW-1", Instant.now()));
    }
}

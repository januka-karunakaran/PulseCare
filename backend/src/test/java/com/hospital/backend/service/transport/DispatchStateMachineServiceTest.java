package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceDispatch;
import com.hospital.backend.repository.transport.AmbulanceDispatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DispatchStateMachineServiceTest {
    @Mock
    private AmbulanceDispatchRepository dispatchRepository;

    @InjectMocks
    private DispatchStateMachineService service;

    @Test
    void rejectsOutOfOrderTransition() {
        AmbulanceDispatch d = new AmbulanceDispatch();
        d.setDispatchNumber("DISP-1");
        d.setStatus("APPROVED");
        when(dispatchRepository.findByDispatchNumber("DISP-1")).thenReturn(Optional.of(d));

        assertThrows(IllegalStateException.class, () -> service.transition("DISP-1", "COMPLETED"));
    }
}

package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.InterfacilityTransfer;
import com.hospital.backend.repository.transport.InterfacilityTransferRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class InterfacilityTransferServiceTest {
    @Mock
    private InterfacilityTransferRepository transferRepository;

    @InjectMocks
    private InterfacilityTransferService service;

    @Test
    void blocksTransferWithoutReceivingAcceptance() {
        InterfacilityTransfer t = new InterfacilityTransfer();
        t.setTransferId("TRF-1");
        assertThrows(IllegalStateException.class, () -> service.clearForTransfer(t));
    }
}

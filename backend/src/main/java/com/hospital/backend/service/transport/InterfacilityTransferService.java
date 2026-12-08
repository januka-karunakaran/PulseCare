package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.InterfacilityTransfer;
import com.hospital.backend.repository.transport.InterfacilityTransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InterfacilityTransferService {
    private final InterfacilityTransferRepository transferRepository;

    public InterfacilityTransfer clearForTransfer(InterfacilityTransfer transfer) {
        if (transfer.getReceivingAcceptedBy() == null || transfer.getReceivingAcceptedBy().isBlank()) {
            throw new IllegalStateException("Receiving facility human acceptance is required");
        }
        transfer.setExternalApiMode("MANUAL_EXTERNAL_ACK");
        transfer.setStatus("CLEARED");
        return transferRepository.save(transfer);
    }
}

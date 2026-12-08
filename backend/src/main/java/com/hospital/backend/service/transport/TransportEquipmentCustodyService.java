package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportEquipmentCustody;
import com.hospital.backend.repository.transport.TransportEquipmentCustodyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransportEquipmentCustodyService {
    private final TransportEquipmentCustodyRepository repository;

    public TransportEquipmentCustody assignToVehicle(String equipmentBarcode, String vehicleCode) {
        TransportEquipmentCustody eq = repository.findByEquipmentBarcode(equipmentBarcode)
            .orElseThrow(() -> new IllegalArgumentException("Equipment not found: " + equipmentBarcode));
        if (!"AVAILABLE".equals(eq.getStatus())) {
            throw new IllegalStateException("Equipment not available (status=" + eq.getStatus() + ")");
        }
        eq.setVehicleCode(vehicleCode);
        eq.setStatus("ASSIGNED");
        return repository.save(eq);
    }
}

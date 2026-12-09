package com.hospital.backend.service.biomedical;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class MaintenanceWorkOrderService {

    private final Set<String> consumedKeys = ConcurrentHashMap.newKeySet();

    public int consumeSparePart(String idempotencyKey, int availableStock, int requestedQty) {
        if (requestedQty <= 0) {
            throw new IllegalArgumentException("Requested spare-parts quantity must be positive");
        }
        if (availableStock - requestedQty < 0) {
            throw new IllegalStateException("Insufficient spare-parts stock");
        }
        if (!consumedKeys.add(idempotencyKey)) {
            return availableStock;
        }
        return availableStock - requestedQty;
    }
}

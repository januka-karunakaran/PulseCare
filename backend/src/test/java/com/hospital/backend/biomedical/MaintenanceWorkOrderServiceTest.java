package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hospital.backend.service.biomedical.MaintenanceWorkOrderService;
import org.junit.jupiter.api.Test;

class MaintenanceWorkOrderServiceTest {

    @Test
    void preventsNegativeStockAndDuplicateConsumption() {
        MaintenanceWorkOrderService service = new MaintenanceWorkOrderService();
        assertThrows(IllegalStateException.class, () -> service.consumeSparePart("k-1", 2, 5));
        assertEquals(3, service.consumeSparePart("k-2", 5, 2));
        assertEquals(3, service.consumeSparePart("k-2", 3, 2));
    }
}

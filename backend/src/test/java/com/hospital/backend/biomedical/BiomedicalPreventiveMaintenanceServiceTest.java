package com.hospital.backend.biomedical;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.biomedical.BiomedicalPreventiveMaintenanceService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BiomedicalPreventiveMaintenanceServiceTest {

    @Test
    void flagsOverdueMaintenance() {
        BiomedicalPreventiveMaintenanceService service = new BiomedicalPreventiveMaintenanceService();
        assertEquals("OVERDUE_ESCALATED",
                service.evaluateScheduleStatus(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 9)));
    }
}

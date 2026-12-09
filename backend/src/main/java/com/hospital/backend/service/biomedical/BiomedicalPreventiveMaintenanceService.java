package com.hospital.backend.service.biomedical;

import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class BiomedicalPreventiveMaintenanceService {

    public String evaluateScheduleStatus(LocalDate dueDate, LocalDate today) {
        if (dueDate.isBefore(today)) {
            return "OVERDUE_ESCALATED";
        }
        return "SCHEDULED";
    }
}

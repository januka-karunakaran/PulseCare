package com.hospital.backend.service.readiness;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DatabaseSchemaAuditService {

    public List<String> getRequiredUniqueCollections() {
        return List.of(
                "patient_portal_account_links",
                "portal_appointment_bookings",
                "hr_employee_masters",
                "payroll_runs",
                "finance_journal_entries",
                "cssd_instrument_trays",
                "biomedical_equipment"
        );
    }
}

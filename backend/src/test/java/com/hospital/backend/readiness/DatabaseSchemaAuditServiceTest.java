package com.hospital.backend.readiness;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.readiness.DatabaseSchemaAuditService;
import org.junit.jupiter.api.Test;

class DatabaseSchemaAuditServiceTest {

    @Test
    void listsCriticalUniqueConstraintCollections() {
        DatabaseSchemaAuditService service = new DatabaseSchemaAuditService();
        assertTrue(service.getRequiredUniqueCollections().contains("finance_journal_entries"));
        assertTrue(service.getRequiredUniqueCollections().contains("payroll_runs"));
    }
}

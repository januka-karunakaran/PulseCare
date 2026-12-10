package com.hospital.backend.readiness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.ehr.FailClosedBinaryStorageAdapter;
import com.hospital.backend.service.finance.FinanceBudgetReportService;
import com.hospital.backend.service.payroll.PayrollDisbursementService;
import com.hospital.backend.service.portal.FailClosedTelehealthMediaAdapter;
import com.hospital.backend.util.PhiRedactionUtil;
import org.junit.jupiter.api.Test;

class Phase15SecurityHardeningTest {

    @Test
    void enforcesFailClosedProvidersPhiRedactionAndCsvInjectionProtection() {
        assertThrows(IllegalStateException.class,
                () -> new FailClosedBinaryStorageAdapter().storePrivate("k", new byte[] {1}));
        assertThrows(IllegalStateException.class,
                () -> new FailClosedTelehealthMediaAdapter().createJoinGrant("a", "u", "PATIENT"));
        assertThrows(IllegalStateException.class,
                () -> new PayrollDisbursementService().executeAutomatedBankTransfer("run-1"));

        String redacted = PhiRedactionUtil.redact("Email user@example.com");
        assertFalse(redacted.contains("user@example.com"));
        assertTrue(redacted.contains("[REDACTED_EMAIL]"));

        FinanceBudgetReportService reportService = new FinanceBudgetReportService();
        assertEquals("'=1+1", reportService.sanitizeCsvCell("=1+1"));
    }
}

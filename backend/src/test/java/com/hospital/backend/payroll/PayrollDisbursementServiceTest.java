package com.hospital.backend.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hospital.backend.service.payroll.PayrollDisbursementService;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PayrollDisbursementServiceTest {

    @Test
    void doesNotMarkPaidOnPreparationAndFailsClosedOnBankTransfer() {
        PayrollDisbursementService service = new PayrollDisbursementService();
        Map<String, Object> prep = service.preparePaymentInstruction("run-1");
        assertEquals(false, prep.get("paid"));
        assertEquals("NOT_CONFIGURED", prep.get("bankProviderStatus"));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.executeAutomatedBankTransfer("run-1"));
        assertTrue(ex.getMessage().contains("NOT_CONFIGURED"));
    }
}

package com.hospital.backend.service.payroll;

import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PayrollDisbursementService {

    public String getBankProviderStatus() {
        return "NOT_CONFIGURED";
    }

    public Map<String, Object> preparePaymentInstruction(String runId) {
        return Map.of(
                "runId", runId,
                "instructionStatus", "PREPARED_NOT_SETTLED",
                "paid", false,
                "bankProviderStatus", getBankProviderStatus()
        );
    }

    public void executeAutomatedBankTransfer(String runId) {
        throw new IllegalStateException("Payroll banking provider is NOT_CONFIGURED");
    }
}

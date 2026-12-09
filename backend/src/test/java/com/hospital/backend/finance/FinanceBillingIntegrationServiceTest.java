package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.hospital.backend.service.finance.FinanceBillingIntegrationService;
import com.hospital.backend.service.finance.FinanceJournalService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FinanceBillingIntegrationServiceTest {

    @Test
    void blocksUnfinalizedInvoiceAndPostsFinalizedInvoice() {
        FinanceJournalService journalService = mock(FinanceJournalService.class);
        FinanceBillingIntegrationService service = new FinanceBillingIntegrationService(journalService);

        assertThrows(IllegalStateException.class,
                () -> service.postFinalizedInvoice("fac-1", "2026-12", "inv-1", new BigDecimal("5000.00"), false));

        service.postFinalizedInvoice("fac-1", "2026-12", "inv-1", new BigDecimal("5000.00"), true);
        verify(journalService).postJournal(org.mockito.ArgumentMatchers.any());
    }
}

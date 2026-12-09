package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.hospital.backend.service.finance.FinanceJournalService;
import com.hospital.backend.service.finance.FinanceProcurementApService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FinanceProcurementApServiceTest {

    @Test
    void requiresGrnBeforeRecognizingSupplierAp() {
        FinanceJournalService journalService = mock(FinanceJournalService.class);
        FinanceProcurementApService service = new FinanceProcurementApService(journalService);

        assertThrows(IllegalStateException.class,
                () -> service.recognizeSupplierInvoice("fac-1", "2026-12", "sinv-1", "", new BigDecimal("8000.00")));

        service.recognizeSupplierInvoice("fac-1", "2026-12", "sinv-1", "GRN-001", new BigDecimal("8000.00"));
        verify(journalService).postJournal(org.mockito.ArgumentMatchers.any());
    }
}

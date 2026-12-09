package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.finance.AccountingPeriod;
import com.hospital.backend.repository.finance.AccountingPeriodRepository;
import com.hospital.backend.service.finance.FinanceJournalService;
import com.hospital.backend.service.finance.FinancePeriodClosingService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FinancePeriodClosingServiceTest {

    @Test
    void blocksUnbalancedPeriodClose() {
        AccountingPeriodRepository repo = mock(AccountingPeriodRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findByPeriodCodeAndFacilityId("2026-12", "fac-1"))
                .thenReturn(Optional.of(AccountingPeriod.builder().periodCode("2026-12").status("OPEN").build()));
        FinancePeriodClosingService service = new FinancePeriodClosingService(repo, mock(FinanceJournalService.class));

        assertThrows(IllegalStateException.class, () -> service.closePeriod(
                "2026-12", "fac-1", new BigDecimal("100.00"), new BigDecimal("90.00")));
        assertEquals("CLOSED", service.closePeriod(
                "2026-12", "fac-1", new BigDecimal("100.00"), new BigDecimal("100.00")).getStatus());
    }
}

package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.finance.AccountingPeriod;
import com.hospital.backend.repository.finance.AccountingPeriodRepository;
import com.hospital.backend.service.finance.AccountingPeriodService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AccountingPeriodServiceTest {

    @Test
    void rejectsPostingIntoClosedPeriod() {
        AccountingPeriodRepository repo = mock(AccountingPeriodRepository.class);
        when(repo.findByPeriodCodeAndFacilityId("2026-11", "fac-1"))
                .thenReturn(Optional.of(AccountingPeriod.builder().periodCode("2026-11").status("CLOSED").build()));
        AccountingPeriodService service = new AccountingPeriodService(repo);
        assertThrows(IllegalStateException.class, () -> service.requireOpenPeriod("2026-11", "fac-1"));
    }
}

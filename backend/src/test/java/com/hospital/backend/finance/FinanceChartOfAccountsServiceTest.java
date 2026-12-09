package com.hospital.backend.finance;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.finance.FinanceAccount;
import com.hospital.backend.repository.finance.FinanceAccountRepository;
import com.hospital.backend.service.finance.FinanceChartOfAccountsService;
import org.junit.jupiter.api.Test;

class FinanceChartOfAccountsServiceTest {

    @Test
    void preventsSelfParentCycle() {
        FinanceChartOfAccountsService service = new FinanceChartOfAccountsService(mock(FinanceAccountRepository.class));
        FinanceAccount selfParent = FinanceAccount.builder()
                .accountCode("1000")
                .parentAccountCode("1000")
                .build();
        assertThrows(IllegalArgumentException.class, () -> service.saveAccount(selfParent));
    }
}

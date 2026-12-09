package com.hospital.backend.service.finance;

import com.hospital.backend.model.finance.FinanceAccount;
import com.hospital.backend.repository.finance.FinanceAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinanceChartOfAccountsService {

    private final FinanceAccountRepository repository;

    public FinanceAccount saveAccount(FinanceAccount account) {
        if (account.getAccountCode().equals(account.getParentAccountCode())) {
            throw new IllegalArgumentException("Account cannot be its own parent");
        }
        return repository.save(account);
    }
}

package com.hospital.backend.repository.finance;

import com.hospital.backend.model.finance.FinanceAccount;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FinanceAccountRepository extends MongoRepository<FinanceAccount, String> {
    Optional<FinanceAccount> findByAccountCode(String accountCode);
}

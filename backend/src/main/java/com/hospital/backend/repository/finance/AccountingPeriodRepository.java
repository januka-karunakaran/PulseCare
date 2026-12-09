package com.hospital.backend.repository.finance;

import com.hospital.backend.model.finance.AccountingPeriod;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AccountingPeriodRepository extends MongoRepository<AccountingPeriod, String> {
    Optional<AccountingPeriod> findByPeriodCodeAndFacilityId(String periodCode, String facilityId);
}

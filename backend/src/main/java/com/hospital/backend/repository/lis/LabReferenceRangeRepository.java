package com.hospital.backend.repository.lis;

import com.hospital.backend.enums.lis.LisRuleGovernanceStatus;
import com.hospital.backend.model.lis.LabReferenceRange;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LabReferenceRangeRepository extends MongoRepository<LabReferenceRange, String> {
    List<LabReferenceRange> findByTestCodeAndGovernanceStatusOrderByRangeVersionDesc(
            String testCode,
            LisRuleGovernanceStatus governanceStatus
    );

    List<LabReferenceRange> findByTestCodeOrderByRangeVersionDesc(String testCode);
}

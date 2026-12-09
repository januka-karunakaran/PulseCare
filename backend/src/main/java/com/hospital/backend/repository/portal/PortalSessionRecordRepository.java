package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalSessionRecord;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalSessionRecordRepository extends MongoRepository<PortalSessionRecord, String> {
    List<PortalSessionRecord> findByPrincipalIdAndRevokedFalse(String principalId);
}

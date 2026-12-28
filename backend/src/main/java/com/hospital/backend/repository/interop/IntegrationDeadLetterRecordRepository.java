package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.IntegrationDeadLetterRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IntegrationDeadLetterRecordRepository extends MongoRepository<IntegrationDeadLetterRecord, String> {
    List<IntegrationDeadLetterRecord> findByReplayedFalseOrderByDeadLetteredAtDesc();
}

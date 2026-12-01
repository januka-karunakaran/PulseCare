package com.hospital.backend.repository;

import com.hospital.backend.model.DisposalRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DisposalRecordRepository extends MongoRepository<DisposalRecord, String> {

    Optional<DisposalRecord> findByDisposalNumber(String disposalNumber);

    Page<DisposalRecord> findByMedicineId(String medicineId, Pageable pageable);

    long count();
}

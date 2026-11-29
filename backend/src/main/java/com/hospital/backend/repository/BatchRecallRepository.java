package com.hospital.backend.repository;

import com.hospital.backend.enums.RecallStatus;
import com.hospital.backend.model.BatchRecall;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BatchRecallRepository extends MongoRepository<BatchRecall, String> {

    Optional<BatchRecall> findByRecallNumber(String recallNumber);

    List<BatchRecall> findByMedicineIdAndBatchNumberAndStatus(String medicineId, String batchNumber, RecallStatus status);

    Page<BatchRecall> findByStatus(RecallStatus status, Pageable pageable);

    long countBySupplierId(String supplierId);

    long count();
}

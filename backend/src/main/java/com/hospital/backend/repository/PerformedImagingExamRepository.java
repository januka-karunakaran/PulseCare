package com.hospital.backend.repository;

import com.hospital.backend.model.PerformedImagingExam;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PerformedImagingExamRepository extends MongoRepository<PerformedImagingExam, String> {
    Optional<PerformedImagingExam> findByOrderId(String orderId);
}

package com.hospital.backend.repository.quality;

import com.hospital.backend.model.quality.SafetyAdverseEventReview;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SafetyAdverseEventReviewRepository extends MongoRepository<SafetyAdverseEventReview, String> {
}

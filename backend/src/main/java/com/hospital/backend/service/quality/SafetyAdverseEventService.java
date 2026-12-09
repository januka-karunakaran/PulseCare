package com.hospital.backend.service.quality;

import com.hospital.backend.model.quality.SafetyAdverseEventReview;
import com.hospital.backend.repository.quality.SafetyAdverseEventReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SafetyAdverseEventService {

    private final SafetyAdverseEventReviewRepository repository;

    public SafetyAdverseEventReview getRestrictedReview(String id, String role) {
        if (!"QUALITY_OFFICER".equals(role) && !"SAFETY_OFFICER".equals(role) && !"ADMIN".equals(role)) {
            throw new SecurityException("Adverse event investigation restricted to authorized roles");
        }
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Adverse event review not found"));
    }
}

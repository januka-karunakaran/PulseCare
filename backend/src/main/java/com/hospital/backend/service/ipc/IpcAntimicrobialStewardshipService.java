package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcAntimicrobialStewardshipReview;
import com.hospital.backend.repository.ipc.IpcAntimicrobialStewardshipReviewRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IpcAntimicrobialStewardshipService {

    private final IpcAntimicrobialStewardshipReviewRepository repository;

    public IpcAntimicrobialStewardshipReview recordReview(IpcAntimicrobialStewardshipReview review) {
        if (review.getReviewerClinicianId() == null || review.getReviewerClinicianId().isBlank()) {
            throw new SecurityException("Authorized human reviewer is required");
        }
        review.setAutoPrescriptionModified(false);
        review.setReviewedAtUtc(Instant.now());
        return repository.save(review);
    }
}

package com.hospital.backend.repository.ipc;

import com.hospital.backend.model.ipc.IpcAntimicrobialStewardshipReview;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IpcAntimicrobialStewardshipReviewRepository
        extends MongoRepository<IpcAntimicrobialStewardshipReview, String> {
}

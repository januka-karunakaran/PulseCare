package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.RestrictedDonorReference;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RestrictedDonorReferenceRepository extends MongoRepository<RestrictedDonorReference, String> {
    Optional<RestrictedDonorReference> findByDonorToken(String donorToken);
}

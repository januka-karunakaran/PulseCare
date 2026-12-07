package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.RestrictedDonorReference;
import com.hospital.backend.repository.bloodbank.RestrictedDonorReferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestrictedDonorReferenceService {
    private final RestrictedDonorReferenceRepository donorRepository;

    public RestrictedDonorReference registerReference(RestrictedDonorReference ref) {
        ref.setEligibilityStatus("UNVERIFIED");
        return donorRepository.save(ref);
    }

    public RestrictedDonorReference getByToken(String donorToken) {
        return donorRepository.findByDonorToken(donorToken)
            .orElseThrow(() -> new IllegalArgumentException("Donor token not found"));
    }
}

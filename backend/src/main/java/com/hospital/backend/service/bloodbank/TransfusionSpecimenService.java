package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionSpecimenCustody;
import com.hospital.backend.repository.bloodbank.TransfusionSpecimenCustodyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransfusionSpecimenService {
    private final TransfusionSpecimenCustodyRepository specimenRepository;

    public TransfusionSpecimenCustody recordSpecimen(TransfusionSpecimenCustody specimen) {
        if (!specimen.isBedsideIdentityVerified()) {
            throw new IllegalStateException("Bedside patient identity verification is required");
        }
        return specimenRepository.save(specimen);
    }
}

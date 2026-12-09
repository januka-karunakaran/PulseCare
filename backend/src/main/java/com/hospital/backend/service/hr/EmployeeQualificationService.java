package com.hospital.backend.service.hr;

import com.hospital.backend.model.hr.EmployeeQualification;
import com.hospital.backend.repository.hr.EmployeeQualificationRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeQualificationService {

    private final EmployeeQualificationRepository repository;

    public void requireVerifiedQualification(String qualificationId, LocalDate asOf) {
        EmployeeQualification q = repository.findById(qualificationId)
                .orElseThrow(() -> new SecurityException("Qualification not found"));
        if (!"VERIFIED".equals(q.getVerificationStatus())) {
            throw new SecurityException("Unverified qualification cannot grant clinical privileges");
        }
        if (q.getExpiryDate() != null && q.getExpiryDate().isBefore(asOf)) {
            throw new SecurityException("Qualification expired");
        }
    }
}

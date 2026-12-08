package com.hospital.backend.service.ehr;

import com.hospital.backend.dto.ehr.EhrReferralPackageDTO;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class EhrReferralPackageService {

    public EhrReferralPackageDTO buildPackage(String patientId, String recipientFacility, String approvedBy) {
        if (approvedBy == null || approvedBy.isBlank()) {
            throw new IllegalArgumentException("Human approval required for referral package");
        }
        return new EhrReferralPackageDTO(
            patientId,
            recipientFacility,
            Instant.now(),
            approvedBy,
            "MANUAL_EXPORT_NO_AUTO_TRANSMIT"
        );
    }
}

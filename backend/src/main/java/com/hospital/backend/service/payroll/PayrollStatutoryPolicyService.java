package com.hospital.backend.service.payroll;

import com.hospital.backend.model.payroll.PayrollStatutoryPolicy;
import com.hospital.backend.repository.payroll.PayrollStatutoryPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PayrollStatutoryPolicyService {

    private final PayrollStatutoryPolicyRepository repository;

    public PayrollStatutoryPolicy requireVerifiedPolicy(String facilityId) {
        return repository.findByFacilityIdAndStatus(facilityId, "VERIFIED_APPROVED")
                .orElseThrow(() -> new IllegalStateException(
                        "Statutory payroll policy is NOT_CONFIGURED or unverified for facility " + facilityId));
    }
}

package com.hospital.backend.service.bloodbank;

import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class SpecialComponentRequirementService {

    public void verifyRequirements(Set<String> requiredAttributes, Set<String> unitAttributes, String exceptionApprovedBy) {
        if (requiredAttributes == null || requiredAttributes.isEmpty()) {
            return;
        }
        boolean matched = unitAttributes != null && unitAttributes.containsAll(requiredAttributes);
        if (!matched && (exceptionApprovedBy == null || exceptionApprovedBy.isBlank())) {
            throw new IllegalStateException("Special component requirements unmatched without human exception approval");
        }
    }
}

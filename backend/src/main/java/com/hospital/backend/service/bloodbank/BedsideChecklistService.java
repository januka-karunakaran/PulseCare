package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BedsideTransfusionChecklist;
import com.hospital.backend.repository.bloodbank.BedsideTransfusionChecklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BedsideChecklistService {
    private final BedsideTransfusionChecklistRepository checklistRepository;

    public BedsideTransfusionChecklist recordChecklist(BedsideTransfusionChecklist checklist) {
        if (checklist.getPolicyVersion() == null || checklist.getPolicyVersion().isBlank() ||
            checklist.getVerifierOne() == null || checklist.getVerifierOne().isBlank() ||
            checklist.getVerifierTwo() == null || checklist.getVerifierTwo().isBlank()) {
            throw new IllegalArgumentException("Policy version and two-person verification are required");
        }
        checklist.setPassed(checklist.isIdentityMatched() && checklist.isProductMatched());
        if (!checklist.isPassed()) {
            throw new IllegalStateException("Bedside checklist failed: identity or product mismatch");
        }
        return checklistRepository.save(checklist);
    }
}

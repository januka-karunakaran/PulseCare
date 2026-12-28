package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResilientKnowledgeProviderGateway {

    private final MedicationKnowledgeProvider provider;

    public ProviderResult queryInteractions(List<MedicationIdentity> medications) {
        if (provider.getStatus() == MedKnowledgeProviderStatus.NOT_CONFIGURED) {
            return new ProviderResult(MedKnowledgeProviderStatus.NOT_CONFIGURED, provider.getProviderName(),
                    provider.getKnowledgeVersion(), List.of(), "Medication knowledge provider is NOT_CONFIGURED.");
        }
        try {
            List<MedicationKnowledgeProvider.ProviderInteractionFinding> findings = provider.checkInteractions(medications);
            return new ProviderResult(MedKnowledgeProviderStatus.CONFIGURED, provider.getProviderName(),
                    provider.getKnowledgeVersion(), findings != null ? findings : List.of(), null);
        } catch (RuntimeException ex) {
            return new ProviderResult(MedKnowledgeProviderStatus.UNAVAILABLE, provider.getProviderName(),
                    provider.getKnowledgeVersion(), List.of(), "Provider unavailable: " + ex.getMessage());
        }
    }

    public record ProviderResult(
            MedKnowledgeProviderStatus status,
            String providerName,
            String knowledgeVersion,
            List<MedicationKnowledgeProvider.ProviderInteractionFinding> findings,
            String limitationNote
    ) {}
}

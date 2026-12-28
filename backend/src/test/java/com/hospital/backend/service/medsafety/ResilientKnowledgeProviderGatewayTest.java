package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedKnowledgeProviderStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResilientKnowledgeProviderGatewayTest {

    @Test
    void returnsUnavailableOnProviderFailureWithoutFabricatingFindings() {
        MedicationKnowledgeProvider provider = mock(MedicationKnowledgeProvider.class);
        when(provider.getStatus()).thenReturn(MedKnowledgeProviderStatus.CONFIGURED);
        when(provider.getProviderName()).thenReturn("MOCK_EXTERNAL");
        when(provider.getKnowledgeVersion()).thenReturn("2026.1");
        when(provider.checkInteractions(any())).thenThrow(new RuntimeException("Read timed out"));

        ResilientKnowledgeProviderGateway gateway = new ResilientKnowledgeProviderGateway(provider);
        var result = gateway.queryInteractions(List.of());
        assertEquals(MedKnowledgeProviderStatus.UNAVAILABLE, result.status());
        assertTrue(result.findings().isEmpty());
    }
}

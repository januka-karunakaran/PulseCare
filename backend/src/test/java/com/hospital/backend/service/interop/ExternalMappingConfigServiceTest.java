package com.hospital.backend.service.interop;

import com.hospital.backend.enums.Role;
import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.ExternalMappingDefinition;
import com.hospital.backend.repository.interop.ExternalMappingDefinitionRepository;
import com.hospital.backend.security.AuthorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExternalMappingConfigServiceTest {

    @Mock private ExternalMappingDefinitionRepository repository;
    @Mock private AuthorizationService authz;
    @InjectMocks private ExternalMappingConfigService service;

    @Test
    void createVersion_incrementsVersionAndPreservesOriginalPayload() {
        when(authz.getCurrentUser()).thenReturn(User.builder().id("admin-1").role(Role.ADMIN).build());
        when(repository.findBySystemIdAndResourceTypeOrderByMappingVersionDesc("SYS-1", "Observation"))
                .thenReturn(List.of(ExternalMappingDefinition.builder().mappingVersion(1).build()));
        when(repository.save(any(ExternalMappingDefinition.class))).thenAnswer(inv -> inv.getArgument(0));

        ExternalMappingDefinition def = service.createVersion("SYS-1", "Observation", Map.of("ext.val", "valueQuantity.value"));
        assertEquals(2, def.getMappingVersion());
        assertTrue(def.isPreserveOriginalPayload());
    }
}

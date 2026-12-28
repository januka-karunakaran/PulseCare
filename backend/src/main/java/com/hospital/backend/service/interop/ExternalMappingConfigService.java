package com.hospital.backend.service.interop;

import com.hospital.backend.model.User;
import com.hospital.backend.model.interop.ExternalMappingDefinition;
import com.hospital.backend.repository.interop.ExternalMappingDefinitionRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExternalMappingConfigService {

    private final ExternalMappingDefinitionRepository mappingRepository;
    private final AuthorizationService authz;

    public ExternalMappingDefinition createVersion(String systemId, String resourceType, Map<String, String> fieldMappings) {
        int nextVersion = mappingRepository
                .findBySystemIdAndResourceTypeOrderByMappingVersionDesc(systemId, resourceType).stream()
                .mapToInt(m -> m.getMappingVersion() != null ? m.getMappingVersion() : 0)
                .max().orElse(0) + 1;
        User actor = authz.getCurrentUser();
        return mappingRepository.save(ExternalMappingDefinition.builder()
                .systemId(systemId)
                .resourceType(resourceType)
                .mappingVersion(nextVersion)
                .fieldMappings(fieldMappings != null ? fieldMappings : Map.of())
                .preserveOriginalPayload(true)
                .active(true)
                .createdByUserId(actor.getId())
                .createdAt(Instant.now())
                .build());
    }

    public List<ExternalMappingDefinition> getMappings(String systemId, String resourceType) {
        return mappingRepository.findBySystemIdAndResourceTypeOrderByMappingVersionDesc(systemId, resourceType);
    }
}

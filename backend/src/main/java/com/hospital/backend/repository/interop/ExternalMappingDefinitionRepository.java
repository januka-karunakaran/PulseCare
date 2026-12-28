package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.ExternalMappingDefinition;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ExternalMappingDefinitionRepository extends MongoRepository<ExternalMappingDefinition, String> {
    List<ExternalMappingDefinition> findBySystemIdAndResourceTypeOrderByMappingVersionDesc(String systemId, String resourceType);
}

package com.hospital.backend.repository.interop;

import com.hospital.backend.model.interop.IntegrationEndpoint;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IntegrationEndpointRepository extends MongoRepository<IntegrationEndpoint, String> {
    List<IntegrationEndpoint> findBySystemId(String systemId);
}

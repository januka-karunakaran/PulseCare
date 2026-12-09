package com.hospital.backend.repository.support;

import com.hospital.backend.model.support.SupportServiceRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SupportServiceRequestRepository extends MongoRepository<SupportServiceRequest, String> {
}

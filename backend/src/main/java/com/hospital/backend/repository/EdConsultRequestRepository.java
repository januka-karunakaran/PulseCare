package com.hospital.backend.repository;

import com.hospital.backend.model.EdConsultRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EdConsultRequestRepository extends MongoRepository<EdConsultRequest, String> {
}

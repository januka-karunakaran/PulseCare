package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.EdPreArrivalAlert;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EdPreArrivalAlertRepository extends MongoRepository<EdPreArrivalAlert, String> {
}

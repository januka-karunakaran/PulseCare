package com.hospital.backend.repository;

import com.hospital.backend.model.IcuFamilyCommunication;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuFamilyCommunicationRepository extends MongoRepository<IcuFamilyCommunication, String> {
}

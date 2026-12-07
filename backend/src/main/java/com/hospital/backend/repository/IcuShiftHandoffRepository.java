package com.hospital.backend.repository;

import com.hospital.backend.model.IcuShiftHandoff;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuShiftHandoffRepository extends MongoRepository<IcuShiftHandoff, String> {
}

package com.hospital.backend.repository;

import com.hospital.backend.model.IcuNursingTask;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IcuNursingTaskRepository extends MongoRepository<IcuNursingTask, String> {
}

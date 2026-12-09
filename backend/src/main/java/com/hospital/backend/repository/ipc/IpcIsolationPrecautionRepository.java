package com.hospital.backend.repository.ipc;

import com.hospital.backend.model.ipc.IpcIsolationPrecaution;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IpcIsolationPrecautionRepository extends MongoRepository<IpcIsolationPrecaution, String> {
}

package com.hospital.backend.repository.ipc;

import com.hospital.backend.model.ipc.IpcOutbreakInvestigation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IpcOutbreakInvestigationRepository extends MongoRepository<IpcOutbreakInvestigation, String> {
}

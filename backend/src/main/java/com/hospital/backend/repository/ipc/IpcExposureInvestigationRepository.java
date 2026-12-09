package com.hospital.backend.repository.ipc;

import com.hospital.backend.model.ipc.IpcExposureInvestigation;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IpcExposureInvestigationRepository extends MongoRepository<IpcExposureInvestigation, String> {
}

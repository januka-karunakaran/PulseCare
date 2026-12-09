package com.hospital.backend.repository.ipc;

import com.hospital.backend.model.ipc.IpcHaiTrackingRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IpcHaiTrackingRecordRepository extends MongoRepository<IpcHaiTrackingRecord, String> {
}

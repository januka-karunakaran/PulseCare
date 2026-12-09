package com.hospital.backend.repository.ipc;

import com.hospital.backend.model.ipc.IpcSurveillanceCase;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IpcSurveillanceCaseRepository extends MongoRepository<IpcSurveillanceCase, String> {
    List<IpcSurveillanceCase> findByFacilityId(String facilityId);
}

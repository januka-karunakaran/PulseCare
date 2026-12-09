package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.HrOvertimeRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HrOvertimeRequestRepository extends MongoRepository<HrOvertimeRequest, String> {
}

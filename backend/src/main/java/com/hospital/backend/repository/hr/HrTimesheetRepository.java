package com.hospital.backend.repository.hr;

import com.hospital.backend.model.hr.HrTimesheet;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HrTimesheetRepository extends MongoRepository<HrTimesheet, String> {
}

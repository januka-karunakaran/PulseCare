package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.TelemedicineSafetyComplaint;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TelemedicineSafetyComplaintRepository extends MongoRepository<TelemedicineSafetyComplaint, String> {
}

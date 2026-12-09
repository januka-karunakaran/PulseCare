package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PatientProfileChangeRequest;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PatientProfileChangeRequestRepository extends MongoRepository<PatientProfileChangeRequest, String> {
    List<PatientProfileChangeRequest> findByPatientIdOrderByCreatedAtDesc(String patientId);
}

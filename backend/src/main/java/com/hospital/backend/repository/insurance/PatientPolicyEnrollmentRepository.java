package com.hospital.backend.repository.insurance;

import com.hospital.backend.model.insurance.PatientPolicyEnrollment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PatientPolicyEnrollmentRepository extends MongoRepository<PatientPolicyEnrollment, String> {
    List<PatientPolicyEnrollment> findByPatientId(String patientId);
}

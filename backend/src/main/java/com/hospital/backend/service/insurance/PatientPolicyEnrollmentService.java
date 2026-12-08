package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PatientPolicyEnrollment;
import com.hospital.backend.repository.insurance.PatientPolicyEnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientPolicyEnrollmentService {
    private final PatientPolicyEnrollmentRepository enrollmentRepository;

    public PatientPolicyEnrollment enroll(PatientPolicyEnrollment enrollment) {
        enrollment.setStatus("UNVERIFIED");
        return enrollmentRepository.save(enrollment);
    }

    public List<PatientPolicyEnrollment> getForPatient(String patientId, String callerPatientId, boolean isStaff) {
        if (!isStaff && !patientId.equals(callerPatientId)) {
            throw new SecurityException("Cross-patient policy access denied");
        }
        return enrollmentRepository.findByPatientId(patientId);
    }
}

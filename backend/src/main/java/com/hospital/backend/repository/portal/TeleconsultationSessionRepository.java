package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.TeleconsultationSession;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TeleconsultationSessionRepository extends MongoRepository<TeleconsultationSession, String> {
    Optional<TeleconsultationSession> findByAppointmentId(String appointmentId);
}

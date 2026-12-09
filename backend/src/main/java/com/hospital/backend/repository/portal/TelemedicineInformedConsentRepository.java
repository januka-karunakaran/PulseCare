package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.TelemedicineInformedConsent;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TelemedicineInformedConsentRepository extends MongoRepository<TelemedicineInformedConsent, String> {
    Optional<TelemedicineInformedConsent> findByAppointmentId(String appointmentId);
}

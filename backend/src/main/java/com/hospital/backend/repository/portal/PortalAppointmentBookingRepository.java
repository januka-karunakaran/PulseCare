package com.hospital.backend.repository.portal;

import com.hospital.backend.model.portal.PortalAppointmentBooking;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PortalAppointmentBookingRepository extends MongoRepository<PortalAppointmentBooking, String> {
    Optional<PortalAppointmentBooking> findByIdempotencyKey(String idempotencyKey);
    Optional<PortalAppointmentBooking> findBySlotIdAndStatus(String slotId, String status);
}

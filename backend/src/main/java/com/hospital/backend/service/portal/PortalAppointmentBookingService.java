package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalAppointmentBooking;
import com.hospital.backend.repository.portal.PortalAppointmentBookingRepository;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalAppointmentBookingService {

    private final PatientPortalLinkingService linkingService;
    private final PortalAppointmentBookingRepository bookingRepository;

    public PortalAppointmentBooking bookSlot(
            String principalId,
            String patientId,
            String facilityId,
            String slotId,
            String idempotencyKey) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("idempotencyKey is required");
        }
        Optional<PortalAppointmentBooking> existingKey = bookingRepository.findByIdempotencyKey(idempotencyKey);
        if (existingKey.isPresent()) {
            return existingKey.get();
        }
        bookingRepository.findBySlotIdAndStatus(slotId, "BOOKED").ifPresent(b -> {
            throw new IllegalStateException("Slot already booked: " + slotId);
        });
        PortalAppointmentBooking booking = PortalAppointmentBooking.builder()
                .patientId(patientId)
                .facilityId(facilityId)
                .slotId(slotId)
                .idempotencyKey(idempotencyKey)
                .status("BOOKED")
                .createdAt(Instant.now())
                .build();
        return bookingRepository.save(booking);
    }
}

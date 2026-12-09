package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalAppointmentBooking;
import com.hospital.backend.repository.portal.PortalAppointmentBookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalAppointmentLifecycleService {

    private final PatientPortalLinkingService linkingService;
    private final PortalAppointmentBookingRepository bookingRepository;

    public PortalAppointmentBooking cancelBooking(
            String principalId,
            String patientId,
            String facilityId,
            String bookingId,
            String reason) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Cancellation reason is required");
        }
        PortalAppointmentBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!booking.getPatientId().equals(patientId)) {
            throw new SecurityException("Cannot cancel another patient's booking");
        }
        booking.setStatus("CANCELLED");
        return bookingRepository.save(booking);
    }

    public PortalAppointmentBooking rescheduleBooking(
            String principalId,
            String patientId,
            String facilityId,
            String bookingId,
            String newSlotId) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        PortalAppointmentBooking existing = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!existing.getPatientId().equals(patientId)) {
            throw new SecurityException("Cannot reschedule another patient's booking");
        }
        bookingRepository.findBySlotIdAndStatus(newSlotId, "BOOKED").ifPresent(b -> {
            throw new IllegalStateException("Target slot is already booked; original booking preserved");
        });
        existing.setSlotId(newSlotId);
        return bookingRepository.save(existing);
    }
}

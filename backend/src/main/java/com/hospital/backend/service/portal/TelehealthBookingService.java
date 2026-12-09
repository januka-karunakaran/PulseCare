package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalAppointmentBooking;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelehealthBookingService {

    private final TelehealthClinicianService clinicianService;
    private final PortalAppointmentBookingService bookingService;

    public PortalAppointmentBooking bookTeleconsultation(
            String principalId,
            String patientId,
            String facilityId,
            String clinicianId,
            String slotId,
            String idempotencyKey) {
        clinicianService.requireVerifiedClinician(clinicianId);
        return bookingService.bookSlot(principalId, patientId, facilityId, slotId, idempotencyKey);
    }
}

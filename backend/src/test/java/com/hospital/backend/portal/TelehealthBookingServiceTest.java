package com.hospital.backend.portal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.hospital.backend.service.portal.PortalAppointmentBookingService;
import com.hospital.backend.service.portal.TelehealthBookingService;
import com.hospital.backend.service.portal.TelehealthClinicianService;
import org.junit.jupiter.api.Test;

class TelehealthBookingServiceTest {

    @Test
    void verifiesClinicianBeforeBookingSlot() {
        TelehealthClinicianService clinicianService = mock(TelehealthClinicianService.class);
        PortalAppointmentBookingService bookingService = mock(PortalAppointmentBookingService.class);
        TelehealthBookingService service = new TelehealthBookingService(clinicianService, bookingService);

        service.bookTeleconsultation("user-1", "pat-1", "fac-1", "doc-1", "slot-1", "idem-1");
        verify(clinicianService).requireVerifiedClinician("doc-1");
        verify(bookingService).bookSlot("user-1", "pat-1", "fac-1", "slot-1", "idem-1");
    }
}

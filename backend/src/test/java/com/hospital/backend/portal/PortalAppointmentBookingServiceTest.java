package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalAppointmentBooking;
import com.hospital.backend.repository.portal.PortalAppointmentBookingRepository;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalAppointmentBookingService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PortalAppointmentBookingServiceTest {

    @Test
    void enforcesIdempotencyAndPreventsDoubleBooking() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalAppointmentBookingRepository repo = mock(PortalAppointmentBookingRepository.class);
        PortalAppointmentBookingService service = new PortalAppointmentBookingService(linkingService, repo);

        PortalAppointmentBooking existing = PortalAppointmentBooking.builder()
                .id("bk-1")
                .slotId("slot-1")
                .idempotencyKey("idem-1")
                .status("BOOKED")
                .build();

        when(repo.findByIdempotencyKey("idem-1")).thenReturn(Optional.of(existing));
        assertEquals("bk-1", service.bookSlot("user-1", "pat-1", "fac-1", "slot-1", "idem-1").getId());

        when(repo.findByIdempotencyKey("idem-2")).thenReturn(Optional.empty());
        when(repo.findBySlotIdAndStatus("slot-1", "BOOKED")).thenReturn(Optional.of(existing));
        assertThrows(IllegalStateException.class,
                () -> service.bookSlot("user-1", "pat-1", "fac-1", "slot-1", "idem-2"));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }
}

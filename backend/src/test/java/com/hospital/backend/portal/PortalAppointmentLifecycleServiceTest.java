package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalAppointmentBooking;
import com.hospital.backend.repository.portal.PortalAppointmentBookingRepository;
import com.hospital.backend.service.portal.PatientPortalLinkingService;
import com.hospital.backend.service.portal.PortalAppointmentLifecycleService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PortalAppointmentLifecycleServiceTest {

    @Test
    void preservesOriginalBookingWhenTargetSlotIsUnavailable() {
        PatientPortalLinkingService linkingService = mock(PatientPortalLinkingService.class);
        PortalAppointmentBookingRepository repo = mock(PortalAppointmentBookingRepository.class);
        PortalAppointmentLifecycleService service = new PortalAppointmentLifecycleService(linkingService, repo);

        PortalAppointmentBooking original = PortalAppointmentBooking.builder()
                .id("bk-1")
                .patientId("pat-1")
                .slotId("slot-1")
                .status("BOOKED")
                .build();
        when(repo.findById("bk-1")).thenReturn(Optional.of(original));
        when(repo.findBySlotIdAndStatus("slot-2", "BOOKED"))
                .thenReturn(Optional.of(PortalAppointmentBooking.builder().id("bk-2").build()));

        assertThrows(IllegalStateException.class,
                () -> service.rescheduleBooking("user-1", "pat-1", "fac-1", "bk-1", "slot-2"));
        assertEquals("BOOKED", original.getStatus());
        assertEquals("slot-1", original.getSlotId());
    }
}

package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalMessageThread;
import com.hospital.backend.repository.portal.PortalMessageThreadRepository;
import com.hospital.backend.service.portal.PortalStaffInboxService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PortalStaffInboxServiceTest {

    @Test
    void deniesCrossFacilityThreadRouting() {
        PortalMessageThreadRepository repo = mock(PortalMessageThreadRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PortalStaffInboxService service = new PortalStaffInboxService(repo);

        PortalMessageThread thread = PortalMessageThread.builder()
                .id("thr-1")
                .facilityId("fac-1")
                .department("OPD")
                .build();
        when(repo.findById("thr-1")).thenReturn(Optional.of(thread));

        assertThrows(SecurityException.class, () -> service.assignThread("thr-1", "fac-2", "CARDIOLOGY"));
        assertEquals("CARDIOLOGY", service.assignThread("thr-1", "fac-1", "CARDIOLOGY").getDepartment());
    }
}

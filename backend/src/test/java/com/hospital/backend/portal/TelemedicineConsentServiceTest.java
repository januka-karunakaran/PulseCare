package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.TelemedicineInformedConsent;
import com.hospital.backend.repository.portal.TelemedicineInformedConsentRepository;
import com.hospital.backend.service.portal.TelemedicineConsentService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TelemedicineConsentServiceTest {

    @Test
    void blocksAccessWhenConsentMissingOrWithdrawn() {
        TelemedicineInformedConsentRepository repo = mock(TelemedicineInformedConsentRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        TelemedicineConsentService service = new TelemedicineConsentService(repo);

        when(repo.findByAppointmentId("apt-1")).thenReturn(Optional.empty());
        assertThrows(SecurityException.class, () -> service.requireActiveConsent("apt-1"));

        TelemedicineInformedConsent consent = TelemedicineInformedConsent.builder()
                .appointmentId("apt-1")
                .withdrawn(false)
                .build();
        when(repo.findByAppointmentId("apt-1")).thenReturn(Optional.of(consent));
        assertDoesNotThrow(() -> service.requireActiveConsent("apt-1"));

        service.withdrawConsent("apt-1");
        assertThrows(SecurityException.class, () -> service.requireActiveConsent("apt-1"));
    }
}

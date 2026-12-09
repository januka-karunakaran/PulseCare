package com.hospital.backend.ipc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.ipc.IpcSurveillanceCase;
import com.hospital.backend.repository.ipc.IpcSurveillanceCaseRepository;
import com.hospital.backend.service.ipc.IpcSurveillanceService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class IpcSurveillanceServiceTest {

    @Test
    void requiresClinicianReviewToConfirmCase() {
        IpcSurveillanceCaseRepository repo = mock(IpcSurveillanceCaseRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findById("case-1")).thenReturn(Optional.of(
                IpcSurveillanceCase.builder().id("case-1").classification("SUSPECTED").build()));

        IpcSurveillanceService service = new IpcSurveillanceService(repo);
        assertThrows(SecurityException.class, () -> service.confirmCase("case-1", ""));
        assertEquals("CONFIRMED", service.confirmCase("case-1", "doc-1").getClassification());
    }
}

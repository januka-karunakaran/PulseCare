package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.support.HousekeepingTask;
import com.hospital.backend.repository.support.HousekeepingTaskRepository;
import com.hospital.backend.service.support.HousekeepingVerificationService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class HousekeepingVerificationServiceTest {

    @Test
    void requiresSupervisorVerification() {
        HousekeepingTaskRepository repo = mock(HousekeepingTaskRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repo.findById("hk-1")).thenReturn(Optional.of(HousekeepingTask.builder().id("hk-1").build()));

        HousekeepingVerificationService service = new HousekeepingVerificationService(repo);
        assertThrows(SecurityException.class, () -> service.verifyCompletion("hk-1", ""));
        assertEquals("SUPERVISOR_VERIFIED", service.verifyCompletion("hk-1", "sup-1").getStatus());
    }
}

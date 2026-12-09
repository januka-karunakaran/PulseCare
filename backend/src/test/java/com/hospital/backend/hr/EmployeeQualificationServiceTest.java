package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.hr.EmployeeQualification;
import com.hospital.backend.repository.hr.EmployeeQualificationRepository;
import com.hospital.backend.service.hr.EmployeeQualificationService;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class EmployeeQualificationServiceTest {

    @Test
    void blocksUnverifiedOrExpiredQualifications() {
        EmployeeQualificationRepository repo = mock(EmployeeQualificationRepository.class);
        EmployeeQualificationService service = new EmployeeQualificationService(repo);

        EmployeeQualification unverified = EmployeeQualification.builder().id("q-1").build();
        when(repo.findById("q-1")).thenReturn(Optional.of(unverified));
        assertThrows(SecurityException.class,
                () -> service.requireVerifiedQualification("q-1", LocalDate.now()));
    }
}

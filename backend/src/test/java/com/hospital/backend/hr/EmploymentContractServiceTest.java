package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.hr.EmploymentContract;
import com.hospital.backend.repository.hr.EmploymentContractRepository;
import com.hospital.backend.service.hr.EmploymentContractService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class EmploymentContractServiceTest {

    @Test
    void rejectsInvalidDatesAndConflictingActiveContracts() {
        EmploymentContractRepository repo = mock(EmploymentContractRepository.class);
        EmploymentContractService service = new EmploymentContractService(repo);

        EmploymentContract invalidDates = EmploymentContract.builder()
                .employeeId("emp-1")
                .startDate(LocalDate.of(2026, 5, 1))
                .endDate(LocalDate.of(2026, 4, 1))
                .build();
        assertThrows(IllegalArgumentException.class, () -> service.createContract(invalidDates));

        EmploymentContract conflict = EmploymentContract.builder()
                .employeeId("emp-1")
                .startDate(LocalDate.of(2026, 5, 1))
                .status("ACTIVE")
                .build();
        when(repo.findByEmployeeIdAndStatus("emp-1", "ACTIVE")).thenReturn(List.of(conflict));
        assertThrows(IllegalStateException.class, () -> service.createContract(conflict));
    }
}

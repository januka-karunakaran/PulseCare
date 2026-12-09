package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.hr.EmployeeMaster;
import com.hospital.backend.repository.hr.EmployeeMasterRepository;
import com.hospital.backend.service.hr.EmployeeMasterService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class EmployeeMasterServiceTest {

    @Test
    void preventsDuplicateEmployeeNumber() {
        EmployeeMasterRepository repo = mock(EmployeeMasterRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        EmployeeMasterService service = new EmployeeMasterService(repo);

        EmployeeMaster emp = EmployeeMaster.builder()
                .employeeNumber("EMP-001")
                .userId("user-1")
                .facilityId("fac-1")
                .build();
        when(repo.findByEmployeeNumber("EMP-001")).thenReturn(Optional.of(emp));
        assertThrows(IllegalStateException.class, () -> service.createEmployee(emp));

        when(repo.findByEmployeeNumber("EMP-002")).thenReturn(Optional.empty());
        emp.setEmployeeNumber("EMP-002");
        assertEquals("EMP-002", service.createEmployee(emp).getEmployeeNumber());
    }
}

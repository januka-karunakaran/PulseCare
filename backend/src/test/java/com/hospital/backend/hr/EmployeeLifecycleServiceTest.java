package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.hr.EmployeeMaster;
import com.hospital.backend.repository.hr.EmployeeMasterRepository;
import com.hospital.backend.service.hr.EmployeeLifecycleService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class EmployeeLifecycleServiceTest {

    @Test
    void enforcesValidLifecycleTransitions() {
        EmployeeMasterRepository repo = mock(EmployeeMasterRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        EmployeeLifecycleService service = new EmployeeLifecycleService(repo);

        EmployeeMaster emp = EmployeeMaster.builder().id("emp-1").status("ONBOARDING").build();
        when(repo.findById("emp-1")).thenReturn(Optional.of(emp));

        assertThrows(IllegalStateException.class, () -> service.transitionStatus("emp-1", "ARCHIVED"));
        assertEquals("ACTIVE", service.transitionStatus("emp-1", "ACTIVE").getStatus());
    }
}

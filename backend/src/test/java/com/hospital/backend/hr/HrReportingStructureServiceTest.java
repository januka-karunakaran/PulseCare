package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.hr.HrReportingAssignment;
import com.hospital.backend.repository.hr.HrReportingAssignmentRepository;
import com.hospital.backend.service.hr.HrReportingStructureService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class HrReportingStructureServiceTest {

    @Test
    void preventsCyclesAndCrossFacilityReporting() {
        HrReportingAssignmentRepository repo = mock(HrReportingAssignmentRepository.class);
        HrReportingStructureService service = new HrReportingStructureService(repo);

        HrReportingAssignment self = HrReportingAssignment.builder()
                .employeeId("emp-1")
                .managerEmployeeId("emp-1")
                .facilityId("fac-1")
                .build();
        assertThrows(IllegalArgumentException.class, () -> service.assignManager(self));

        when(repo.findByEmployeeId("mgr-1")).thenReturn(Optional.of(
                HrReportingAssignment.builder().employeeId("mgr-1").facilityId("fac-2").build()));
        HrReportingAssignment crossFac = HrReportingAssignment.builder()
                .employeeId("emp-1")
                .managerEmployeeId("mgr-1")
                .facilityId("fac-1")
                .build();
        assertThrows(SecurityException.class, () -> service.assignManager(crossFac));
    }
}

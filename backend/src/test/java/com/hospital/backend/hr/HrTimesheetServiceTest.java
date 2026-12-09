package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.hr.HrTimesheet;
import com.hospital.backend.repository.hr.HrTimesheetRepository;
import com.hospital.backend.service.hr.HrTimesheetService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class HrTimesheetServiceTest {

    @Test
    void onlyApprovedTimesheetsEligibleAndImmutableAfterApproval() {
        HrTimesheetRepository repo = mock(HrTimesheetRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        HrTimesheetService service = new HrTimesheetService(repo);

        HrTimesheet ts = HrTimesheet.builder().id("ts-1").status("SUBMITTED").build();
        assertFalse(service.isEligibleForPayroll(ts));

        when(repo.findById("ts-1")).thenReturn(Optional.of(ts));
        HrTimesheet approved = service.approveTimesheet("ts-1", "mgr-1");
        assertTrue(service.isEligibleForPayroll(approved));
        assertThrows(IllegalStateException.class, () -> service.approveTimesheet("ts-1", "mgr-1"));
    }
}

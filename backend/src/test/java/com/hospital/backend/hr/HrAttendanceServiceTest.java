package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.repository.hr.HrAttendanceRecordRepository;
import com.hospital.backend.service.hr.HrAttendanceService;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class HrAttendanceServiceTest {

    @Test
    void derivesColomboDateAndRejectsInvalidInterval() {
        HrAttendanceRecordRepository repo = mock(HrAttendanceRecordRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        HrAttendanceService service = new HrAttendanceService(repo);

        Instant in = Instant.parse("2026-12-09T02:30:00Z");
        Instant invalidOut = Instant.parse("2026-12-09T01:00:00Z");
        assertThrows(IllegalArgumentException.class,
                () -> service.recordAttendance("emp-1", "fac-1", in, invalidOut));

        var saved = service.recordAttendance("emp-1", "fac-1", in, in.plusSeconds(28800));
        assertEquals(LocalDate.of(2026, 12, 9), saved.getAttendanceDateColombo());
    }
}

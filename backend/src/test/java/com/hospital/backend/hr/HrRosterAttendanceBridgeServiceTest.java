package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.hr.HrRosterAttendanceBridgeService;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class HrRosterAttendanceBridgeServiceTest {

    @Test
    void handlesOvernightShiftsAndLateClassification() {
        HrRosterAttendanceBridgeService service = new HrRosterAttendanceBridgeService();
        Instant start = Instant.parse("2026-12-09T14:30:00Z");
        Instant end = Instant.parse("2026-12-09T22:30:00Z");

        assertEquals("MISSING", service.classifyAttendance(start, end, null, null));
        assertEquals("LATE", service.classifyAttendance(start, end, start.plusSeconds(1800), end));
        assertEquals("ON_TIME", service.classifyAttendance(start, end, start, end));
    }
}

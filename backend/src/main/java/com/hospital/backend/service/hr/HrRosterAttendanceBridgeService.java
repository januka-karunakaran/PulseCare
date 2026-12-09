package com.hospital.backend.service.hr;

import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class HrRosterAttendanceBridgeService {

    public String classifyAttendance(
            Instant scheduledStartUtc,
            Instant scheduledEndUtc,
            Instant actualInUtc,
            Instant actualOutUtc) {
        if (actualInUtc == null) {
            return "MISSING";
        }
        if (Duration.between(scheduledStartUtc, actualInUtc).toMinutes() > 15) {
            return "LATE";
        }
        if (actualOutUtc != null && actualOutUtc.isBefore(scheduledEndUtc.minusSeconds(900))) {
            return "EARLY_DEPARTURE";
        }
        return "ON_TIME";
    }
}

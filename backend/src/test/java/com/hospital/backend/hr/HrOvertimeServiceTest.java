package com.hospital.backend.hr;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.model.hr.HrOvertimeRequest;
import com.hospital.backend.repository.hr.HrOvertimeRequestRepository;
import com.hospital.backend.service.hr.HrOvertimeService;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class HrOvertimeServiceTest {

    @Test
    void rejectsNegativeHours() {
        HrOvertimeService service = new HrOvertimeService(mock(HrOvertimeRequestRepository.class));
        HrOvertimeRequest req = HrOvertimeRequest.builder()
                .employeeId("emp-1")
                .hours(new BigDecimal("-2.0"))
                .startUtc(Instant.now())
                .endUtc(Instant.now().plusSeconds(3600))
                .build();
        assertThrows(IllegalArgumentException.class, () -> service.submitOvertime(req));
    }
}

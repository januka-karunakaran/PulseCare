package com.hospital.backend.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.hospital.backend.service.support.SupportSlaTrackingService;
import org.junit.jupiter.api.Test;

class SupportSlaTrackingServiceTest {

    @Test
    void distinguishesUnavailableDataFromZero() {
        SupportSlaTrackingService service = new SupportSlaTrackingService();
        assertEquals("DATA_UNAVAILABLE", service.summarizeSla(null, null).get("status"));
        assertEquals("COMPUTED", service.summarizeSla(0, 0).get("status"));
    }
}

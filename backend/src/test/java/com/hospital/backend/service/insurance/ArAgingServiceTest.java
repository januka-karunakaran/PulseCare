package com.hospital.backend.service.insurance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ArAgingServiceTest {
    private final ArAgingService service = new ArAgingService();

    @Test
    void classifiesAgingBucketsDeterministically() {
        assertEquals("0-30", service.classifyBucket(15));
        assertEquals("31-60", service.classifyBucket(45));
        assertEquals("61-90", service.classifyBucket(75));
        assertEquals("90+", service.classifyBucket(120));
    }
}

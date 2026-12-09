package com.hospital.backend.quality;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.hospital.backend.repository.quality.SafetyAdverseEventReviewRepository;
import com.hospital.backend.service.quality.SafetyAdverseEventService;
import org.junit.jupiter.api.Test;

class SafetyAdverseEventServiceTest {

    @Test
    void blocksUnauthorizedAccessToAdverseEventReview() {
        SafetyAdverseEventService service = new SafetyAdverseEventService(mock(SafetyAdverseEventReviewRepository.class));
        assertThrows(SecurityException.class, () -> service.getRestrictedReview("ae-1", "RECEPTIONIST"));
    }
}

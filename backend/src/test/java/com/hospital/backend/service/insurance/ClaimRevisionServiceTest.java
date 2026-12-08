package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimRevisionRecord;
import com.hospital.backend.repository.insurance.ClaimRevisionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class ClaimRevisionServiceTest {
    @Mock
    private ClaimRevisionRepository revisionRepository;

    @InjectMocks
    private ClaimRevisionService service;

    @Test
    void requiresJustificationForRevision() {
        ClaimRevisionRecord r = new ClaimRevisionRecord();
        r.setOriginalClaimNumber("CLM-1");
        assertThrows(IllegalArgumentException.class, () -> service.createRevision(r));
    }
}

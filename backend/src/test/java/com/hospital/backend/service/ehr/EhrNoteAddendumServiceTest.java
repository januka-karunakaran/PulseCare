package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrNoteAddendum;
import com.hospital.backend.repository.ehr.EhrNoteAddendumRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class EhrNoteAddendumServiceTest {
    @Mock
    private EhrNoteAddendumRepository addendumRepository;

    @InjectMocks
    private EhrNoteAddendumService service;

    @Test
    void requiresReasonAndAuthorForAddendum() {
        EhrNoteAddendum a = new EhrNoteAddendum();
        a.setParentNoteNumber("N-1");
        assertThrows(IllegalArgumentException.class, () -> service.appendAddendum(a));
    }
}

package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.repository.ehr.EhrClinicalNoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrPatientReleaseServiceTest {
    @Mock
    private EhrClinicalNoteRepository noteRepository;

    @InjectMocks
    private EhrPatientReleaseService service;

    @Test
    void withholdsDraftNotesAndEnforcesIdor() {
        assertThrows(SecurityException.class, () -> service.getReleasedNotesForPatient("PAT-1", "PAT-2"));
        EhrClinicalNote draft = new EhrClinicalNote();
        draft.setStatus("DRAFT");
        EhrClinicalNote signed = new EhrClinicalNote();
        signed.setStatus("SIGNED");
        when(noteRepository.findByPatientId("PAT-1")).thenReturn(List.of(draft, signed));
        assertEquals(1, service.getReleasedNotesForPatient("PAT-1", "PAT-1").size());
    }
}

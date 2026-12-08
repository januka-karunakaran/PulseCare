package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.repository.ehr.EhrClinicalNoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrNoteSignoffServiceTest {
    @Mock
    private EhrClinicalNoteRepository noteRepository;

    @InjectMocks
    private EhrNoteSignoffService service;

    @Test
    void blocksResigningAlreadySignedNote() {
        EhrClinicalNote signed = new EhrClinicalNote();
        signed.setNoteNumber("N-1");
        signed.setStatus("SIGNED");
        when(noteRepository.findByNoteNumber("N-1")).thenReturn(Optional.of(signed));
        assertThrows(IllegalStateException.class, () -> service.signNote("N-1", "DOC-1"));
    }
}

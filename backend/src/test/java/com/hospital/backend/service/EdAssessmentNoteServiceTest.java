package com.hospital.backend.service;

import com.hospital.backend.model.EdAssessmentNote;
import com.hospital.backend.repository.EdAssessmentNoteRepository;
import com.hospital.backend.service.impl.EdAssessmentNoteServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdAssessmentNoteServiceTest {

    @Mock
    private EdAssessmentNoteRepository repository;

    @InjectMocks
    private EdAssessmentNoteServiceImpl service;

    @Test
    void updateNote_blocksEditingFinalizedNote() {
        EdAssessmentNote note = EdAssessmentNote.builder().id("n1").finalized(true).build();
        when(repository.findById("n1")).thenReturn(Optional.of(note));
        assertThrows(IllegalStateException.class, () -> service.updateNote("n1", "edited", "doc1"));
    }
}

package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdAssessmentNote;
import com.hospital.backend.repository.EdAssessmentNoteRepository;
import com.hospital.backend.service.EdAssessmentNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdAssessmentNoteServiceImpl implements EdAssessmentNoteService {

    private final EdAssessmentNoteRepository repository;

    @Override
    public EdAssessmentNote createAndSignNote(String visitId, String clinicalText, String authorId) {
        return repository.save(EdAssessmentNote.builder()
                .visitId(visitId)
                .clinicalText(clinicalText)
                .authorId(authorId)
                .finalized(true)
                .signedAt(Instant.now())
                .build());
    }

    @Override
    public EdAssessmentNote updateNote(String noteId, String newText, String actorId) {
        EdAssessmentNote note = repository.findById(noteId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found: " + noteId));
        if (note.isFinalized()) {
            throw new IllegalStateException("Finalized clinical notes are immutable; create an addendum instead");
        }
        note.setClinicalText(newText);
        return repository.save(note);
    }
}

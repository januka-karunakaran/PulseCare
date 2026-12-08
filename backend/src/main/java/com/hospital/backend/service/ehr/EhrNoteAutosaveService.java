package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.repository.ehr.EhrClinicalNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class EhrNoteAutosaveService {
    private final EhrClinicalNoteRepository noteRepository;

    public EhrClinicalNote autosaveDraft(String noteNumber, Long expectedVersion, String newContent) {
        EhrClinicalNote note = noteRepository.findByNoteNumber(noteNumber)
            .orElseThrow(() -> new IllegalArgumentException("Note not found: " + noteNumber));
        if ("SIGNED".equals(note.getStatus())) {
            throw new IllegalStateException("Cannot edit SIGNED clinical note in place");
        }
        if (!Objects.equals(note.getVersion(), expectedVersion)) {
            throw new IllegalStateException("Optimistic locking conflict on clinical note");
        }
        note.setContent(newContent);
        return noteRepository.save(note);
    }
}

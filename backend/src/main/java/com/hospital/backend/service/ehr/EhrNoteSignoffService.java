package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.repository.ehr.EhrClinicalNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EhrNoteSignoffService {
    private final EhrClinicalNoteRepository noteRepository;

    public EhrClinicalNote signNote(String noteNumber, String clinicianId) {
        if (clinicianId == null || clinicianId.isBlank()) {
            throw new IllegalArgumentException("Authenticated clinician attestation required");
        }
        EhrClinicalNote note = noteRepository.findByNoteNumber(noteNumber)
            .orElseThrow(() -> new IllegalArgumentException("Note not found: " + noteNumber));
        if ("SIGNED".equals(note.getStatus())) {
            throw new IllegalStateException("Clinical note is already SIGNED");
        }
        note.setStatus("SIGNED");
        note.setSignedBy(clinicianId);
        note.setSignedAtUtc(Instant.now());
        return noteRepository.save(note);
    }
}

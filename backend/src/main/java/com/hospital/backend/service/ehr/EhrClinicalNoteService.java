package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrClinicalNote;
import com.hospital.backend.repository.ehr.EhrClinicalNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrClinicalNoteService {
    private final EhrClinicalNoteRepository noteRepository;

    public EhrClinicalNote createDraft(EhrClinicalNote note) {
        note.setStatus("DRAFT");
        note.setSignedBy(null);
        note.setSignedAtUtc(null);
        return noteRepository.save(note);
    }
}

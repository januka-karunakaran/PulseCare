package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrNoteAddendum;
import com.hospital.backend.repository.ehr.EhrNoteAddendumRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrNoteAddendumService {
    private final EhrNoteAddendumRepository addendumRepository;

    public EhrNoteAddendum appendAddendum(EhrNoteAddendum addendum) {
        if (addendum.getReason() == null || addendum.getReason().isBlank() ||
            addendum.getAuthorId() == null || addendum.getAuthorId().isBlank()) {
            throw new IllegalArgumentException("Reason and authorId are required for append-only addendum");
        }
        return addendumRepository.save(addendum);
    }
}

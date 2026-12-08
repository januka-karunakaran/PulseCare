package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrProblemListEntry;
import com.hospital.backend.repository.ehr.EhrProblemListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrProblemListService {
    private final EhrProblemListRepository repository;

    public EhrProblemListEntry addEntry(EhrProblemListEntry entry) {
        if (entry.getDocumentedBy() == null || entry.getDocumentedBy().isBlank()) {
            throw new IllegalArgumentException("Clinician author attribution required");
        }
        return repository.save(entry);
    }
}

package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimRevisionRecord;
import com.hospital.backend.repository.insurance.ClaimRevisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimRevisionService {
    private final ClaimRevisionRepository revisionRepository;

    public ClaimRevisionRecord createRevision(ClaimRevisionRecord record) {
        if (record.getJustification() == null || record.getJustification().isBlank()) {
            throw new IllegalArgumentException("Justification is required for claim revision");
        }
        return revisionRepository.save(record);
    }
}

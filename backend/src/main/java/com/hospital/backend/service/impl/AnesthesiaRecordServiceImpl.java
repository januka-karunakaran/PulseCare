package com.hospital.backend.service.impl;

import com.hospital.backend.model.AnesthesiaRecord;
import com.hospital.backend.repository.AnesthesiaRecordRepository;
import com.hospital.backend.service.AnesthesiaRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnesthesiaRecordServiceImpl implements AnesthesiaRecordService {

    private final AnesthesiaRecordRepository repository;

    @Override
    public AnesthesiaRecord recordManualEntry(String caseId, String techniqueCategory, Instant startAt, Instant endAt, String notes, String actorId) {
        if (endAt != null && startAt != null && endAt.isBefore(startAt)) {
            throw new IllegalArgumentException("Anesthesia endAt cannot be before startAt");
        }
        AnesthesiaRecord rec = AnesthesiaRecord.builder()
                .caseId(caseId)
                .anesthetistId(actorId)
                .techniqueCategory(techniqueCategory)
                .dataSource("MANUAL_NOT_LIVE")
                .startAt(startAt)
                .endAt(endAt)
                .notes(notes)
                .updatedBy(actorId)
                .build();
        return repository.save(rec);
    }

    @Override
    public List<AnesthesiaRecord> getByCase(String caseId) {
        return repository.findByCaseId(caseId);
    }
}

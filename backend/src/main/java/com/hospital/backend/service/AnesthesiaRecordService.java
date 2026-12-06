package com.hospital.backend.service;

import com.hospital.backend.model.AnesthesiaRecord;

import java.time.Instant;
import java.util.List;

public interface AnesthesiaRecordService {
    AnesthesiaRecord recordManualEntry(String caseId, String techniqueCategory, Instant startAt, Instant endAt, String notes, String actorId);
    List<AnesthesiaRecord> getByCase(String caseId);
}

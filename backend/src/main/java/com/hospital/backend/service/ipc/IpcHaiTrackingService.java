package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcHaiTrackingRecord;
import com.hospital.backend.repository.ipc.IpcHaiTrackingRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IpcHaiTrackingService {

    private final IpcHaiTrackingRecordRepository repository;

    public IpcHaiTrackingRecord recordHai(IpcHaiTrackingRecord record) {
        if (record.getCaseDefinitionVersion() == null || record.getCaseDefinitionVersion().isBlank()) {
            throw new IllegalArgumentException("Approved caseDefinitionVersion is required");
        }
        return repository.save(record);
    }
}

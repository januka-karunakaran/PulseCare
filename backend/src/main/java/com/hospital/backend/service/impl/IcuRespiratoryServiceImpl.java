package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuRespiratoryRecord;
import com.hospital.backend.repository.IcuRespiratoryRepository;
import com.hospital.backend.service.IcuRespiratoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuRespiratoryServiceImpl implements IcuRespiratoryService {

    private final IcuRespiratoryRepository repository;

    @Override
    public IcuRespiratoryRecord recordSupport(String encounterId, String supportMode, String recordedSettings, String actorId) {
        return repository.save(IcuRespiratoryRecord.builder()
                .encounterId(encounterId)
                .supportMode(supportMode)
                .recordedSettings(recordedSettings)
                .dataSource("MANUAL_NOT_LIVE")
                .documentedBy(actorId)
                .documentedAt(Instant.now())
                .build());
    }
}

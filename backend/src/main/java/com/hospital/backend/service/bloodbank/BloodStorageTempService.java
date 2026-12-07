package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodStorageTempLog;
import com.hospital.backend.repository.bloodbank.BloodStorageTempLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodStorageTempService {
    private final BloodStorageTempLogRepository logRepository;

    public BloodStorageTempLog recordLog(BloodStorageTempLog log) {
        log.setProvenance("MANUAL_NOT_LIVE");
        return logRepository.save(log);
    }
}

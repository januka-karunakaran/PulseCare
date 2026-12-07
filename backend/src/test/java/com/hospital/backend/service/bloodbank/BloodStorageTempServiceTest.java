package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodStorageTempLog;
import com.hospital.backend.repository.bloodbank.BloodStorageTempLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodStorageTempServiceTest {
    @Mock
    private BloodStorageTempLogRepository logRepository;

    @InjectMocks
    private BloodStorageTempService service;

    @Test
    void enforcesManualNotLiveProvenance() {
        BloodStorageTempLog log = new BloodStorageTempLog();
        log.setProvenance("LIVE_IOT");
        when(logRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        BloodStorageTempLog saved = service.recordLog(log);
        assertEquals("MANUAL_NOT_LIVE", saved.getProvenance());
    }
}

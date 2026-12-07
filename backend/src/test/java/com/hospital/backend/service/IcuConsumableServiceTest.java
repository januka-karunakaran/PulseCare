package com.hospital.backend.service;

import com.hospital.backend.repository.IcuConsumableUsageRepository;
import com.hospital.backend.service.impl.IcuConsumableServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IcuConsumableServiceTest {

    @Mock
    private IcuConsumableUsageRepository repository;

    @InjectMocks
    private IcuConsumableServiceImpl service;

    @Test
    void recordUsage_blocksRecalledOrExpiredLot() {
        assertThrows(IllegalStateException.class, () ->
                service.recordUsage("e1", "TUBE-1", "LOT-1", 1, LocalDate.now().minusDays(1), false, "k1", "nurse1"));
        assertThrows(IllegalStateException.class, () ->
                service.recordUsage("e1", "TUBE-1", "LOT-1", 1, LocalDate.now().plusDays(10), true, "k2", "nurse1"));
    }
}

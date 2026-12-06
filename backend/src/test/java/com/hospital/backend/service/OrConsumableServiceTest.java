package com.hospital.backend.service;

import com.hospital.backend.repository.OrConsumableUsageRepository;
import com.hospital.backend.service.impl.OrConsumableServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OrConsumableServiceTest {

    @Mock
    private OrConsumableUsageRepository repository;

    @InjectMocks
    private OrConsumableServiceImpl service;

    @Test
    void recordUsage_rejectsExpiredOrQuarantinedLot() {
        assertThrows(IllegalStateException.class, () -> service.recordUsage(
                "c1", "SUTURE-1", "LOT-9", 2, "PACK", BigDecimal.TEN,
                LocalDate.now().minusDays(1), false, "idem-1", "nurse1"));

        assertThrows(IllegalStateException.class, () -> service.recordUsage(
                "c1", "SUTURE-1", "LOT-9", 2, "PACK", BigDecimal.TEN,
                LocalDate.now().plusDays(30), true, "idem-2", "nurse1"));
    }
}

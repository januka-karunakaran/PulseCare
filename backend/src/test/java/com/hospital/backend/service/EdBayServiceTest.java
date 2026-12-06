package com.hospital.backend.service;

import com.hospital.backend.repository.EdBayRepository;
import com.hospital.backend.service.impl.EdBayServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdBayServiceTest {

    @Mock
    private EdBayRepository repository;

    @InjectMocks
    private EdBayServiceImpl service;

    @Test
    void createBay_rejectsDuplicateSiteZoneBay() {
        when(repository.existsBySiteIdAndZoneCodeAndBayCode("MAIN", "RESUS", "B-01")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> service.createBay("MAIN", "RESUS", "B-01"));
    }
}

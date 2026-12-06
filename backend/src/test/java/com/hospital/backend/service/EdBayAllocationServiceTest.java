package com.hospital.backend.service;

import com.hospital.backend.repository.EdBayAllocationRepository;
import com.hospital.backend.service.impl.EdBayAllocationServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdBayAllocationServiceTest {

    @Mock
    private EdBayAllocationRepository repository;
    @Mock
    private EdBayService edBayService;

    @InjectMocks
    private EdBayAllocationServiceImpl service;

    @Test
    void allocateBay_blocksDoubleOccupancy() {
        when(edBayService.isBayAvailable("bay1")).thenReturn(true);
        when(repository.existsByBayIdAndActiveTrue("bay1")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> service.allocateBay("bay1", "v1", "k1", "nurse1"));
    }
}

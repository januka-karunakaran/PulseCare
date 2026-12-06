package com.hospital.backend.service;

import com.hospital.backend.repository.EdMedicationOrderRepository;
import com.hospital.backend.service.impl.EdMedicationOrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EdMedicationOrderServiceTest {

    @Mock
    private EdMedicationOrderRepository repository;

    @InjectMocks
    private EdMedicationOrderServiceImpl service;

    @Test
    void createOrder_blocksWithoutAllergyReview() {
        assertThrows(IllegalStateException.class, () ->
                service.createOrder("v1", "p1", "MED-1", "500mg", false, "k1", "doc1"));
    }
}

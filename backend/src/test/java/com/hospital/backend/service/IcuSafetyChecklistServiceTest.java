package com.hospital.backend.service;

import com.hospital.backend.repository.IcuSafetyChecklistRepository;
import com.hospital.backend.service.impl.IcuSafetyChecklistServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IcuSafetyChecklistServiceTest {

    @Mock
    private IcuSafetyChecklistRepository repository;

    @InjectMocks
    private IcuSafetyChecklistServiceImpl service;

    @Test
    void attestChecklist_rejectsEmptyItems() {
        assertThrows(IllegalArgumentException.class,
                () -> service.attestChecklist("e1", "VAP_BUNDLE", "v1", Collections.emptyList(), "nurse1"));
    }
}

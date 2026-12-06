package com.hospital.backend.service;

import com.hospital.backend.repository.ReTriageEventRepository;
import com.hospital.backend.service.impl.ReTriageServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReTriageServiceTest {

    @Mock
    private ReTriageEventRepository repository;

    @InjectMocks
    private ReTriageServiceImpl service;

    @Test
    void recordReTriage_requiresReasonForChange() {
        assertThrows(IllegalArgumentException.class,
                () -> service.recordReTriage("v1", "CAT_3", "CAT_1", "", "v1", "doc1"));
    }
}

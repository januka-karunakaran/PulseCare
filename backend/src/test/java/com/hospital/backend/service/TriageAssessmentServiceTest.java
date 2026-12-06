package com.hospital.backend.service;

import com.hospital.backend.repository.TriageAssessmentRepository;
import com.hospital.backend.service.impl.TriageAssessmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TriageAssessmentServiceTest {

    @Mock
    private TriageAssessmentRepository repository;

    @InjectMocks
    private TriageAssessmentServiceImpl service;

    @Test
    void assignTriage_rejectsMissingCategoryOrPolicy() {
        assertThrows(IllegalArgumentException.class,
                () -> service.assignTriage("v1", "", "CAT_2", "Chest pain", "notes", "nurse1"));
        assertThrows(IllegalArgumentException.class,
                () -> service.assignTriage("v1", "v1", "", "Chest pain", "notes", "nurse1"));
    }
}

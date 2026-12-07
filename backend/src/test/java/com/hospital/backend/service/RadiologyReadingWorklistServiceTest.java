package com.hospital.backend.service;

import com.hospital.backend.model.RadiologyReadingAssignment;
import com.hospital.backend.repository.RadiologyReadingAssignmentRepository;
import com.hospital.backend.service.impl.RadiologyReadingWorklistServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RadiologyReadingWorklistServiceTest {

    @Mock
    private RadiologyReadingAssignmentRepository repository;

    @InjectMocks
    private RadiologyReadingWorklistServiceImpl service;

    @Test
    void claimStudy_blocksConcurrentClaimByAnotherRadiologist() {
        RadiologyReadingAssignment existing = RadiologyReadingAssignment.builder()
                .studyInstanceUid("1.2.3").assignedRadiologistId("rad1").build();
        when(repository.findByStudyInstanceUid("1.2.3")).thenReturn(Optional.of(existing));
        assertThrows(IllegalStateException.class, () -> service.claimStudy("1.2.3", "STAT", "rad2"));
    }
}

package com.hospital.backend.service.lis;

import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabWorklistAssignmentHistory;
import com.hospital.backend.model.lis.LabWorklistItem;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.repository.lis.LabWorklistAssignmentHistoryRepository;
import com.hospital.backend.repository.lis.LabWorklistItemRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LisWorklistAssignmentServiceTest {

    @Mock
    private LabWorklistItemRepository worklistRepository;
    @Mock
    private LabWorklistAssignmentHistoryRepository assignmentHistoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisWorklistAssignmentService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("admin-1").role(Role.ADMIN).build());
    }

    @Test
    void assignWorklistItem_rejectsNonLabRole() {
        when(worklistRepository.findById("w-1")).thenReturn(Optional.of(LabWorklistItem.builder().id("w-1").build()));
        when(userRepository.findById("pat-user")).thenReturn(Optional.of(User.builder().id("pat-user").role(Role.PATIENT).build()));

        assertThrows(BadRequestException.class, () -> service.assignWorklistItem("w-1", "pat-user", "Invalid"));
    }

    @Test
    void assignWorklistItem_assignsLabTechAndLogsHistory() {
        when(worklistRepository.findById("w-1")).thenReturn(Optional.of(
                LabWorklistItem.builder().id("w-1").patientId("pat-1").build()));
        when(userRepository.findById("tech-1")).thenReturn(Optional.of(User.builder().id("tech-1").role(Role.LAB_TECH).build()));
        when(worklistRepository.save(any(LabWorklistItem.class))).thenAnswer(inv -> inv.getArgument(0));

        LabWorklistItem updated = service.assignWorklistItem("w-1", "tech-1", "Bench shift");
        assertEquals("tech-1", updated.getAssignedToUserId());
        verify(assignmentHistoryRepository).save(any(LabWorklistAssignmentHistory.class));
    }
}

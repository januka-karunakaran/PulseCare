package com.hospital.backend.service.lis;

import com.hospital.backend.enums.LabOrderStatus;
import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabOrderStatusHistory;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.lis.LabOrderStatusHistoryRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LisOrderWorkflowServiceTest {

    @Mock
    private LabOrderRepository labOrderRepository;
    @Mock
    private LabOrderStatusHistoryRepository historyRepository;
    @Mock
    private AuthorizationService authz;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisOrderWorkflowService service;

    @BeforeEach
    void setUp() {
        lenient().when(authz.getCurrentUser()).thenReturn(User.builder().id("tech-1").role(Role.LAB_TECH).build());
    }

    @Test
    void transitionOrder_acceptsOrderedAndRecordsHistory() {
        LabOrder order = LabOrder.builder().id("ord-1").patientId("pat-1").status(LabOrderStatus.ORDERED).build();
        when(labOrderRepository.findById("ord-1")).thenReturn(Optional.of(order));
        when(labOrderRepository.save(any(LabOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        LabOrder updated = service.transitionOrder("ord-1", LabOrderStatus.ACCEPTED, "Accepted at lab bench");
        assertEquals(LabOrderStatus.ACCEPTED, updated.getStatus());
        assertNotNull(updated.getAcceptedAt());
        verify(historyRepository).save(any(LabOrderStatusHistory.class));
    }

    @Test
    void transitionOrder_rejectsTransitionFromCompleted() {
        LabOrder order = LabOrder.builder().id("ord-1").status(LabOrderStatus.COMPLETED).build();
        when(labOrderRepository.findById("ord-1")).thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class, () ->
                service.transitionOrder("ord-1", LabOrderStatus.CANCELLED, "Late cancel"));
    }
}

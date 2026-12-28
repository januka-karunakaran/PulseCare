package com.hospital.backend.service.lis;

import com.hospital.backend.enums.OrderPriority;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.enums.lis.LisProcessingStage;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.lis.LabWorklistItem;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabWorklistItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LisWorklistServiceTest {

    @Mock
    private LabWorklistItemRepository worklistRepository;
    @Mock
    private LabOrderRepository orderRepository;
    @Mock
    private LabSpecimenRepository specimenRepository;

    @InjectMocks
    private LisWorklistService service;

    @Test
    void enqueueWorklistItem_usesOrderDepartmentAndPriority() {
        when(orderRepository.findById("ord-1")).thenReturn(Optional.of(
                LabOrder.builder().id("ord-1").patientId("pat-1").priority(OrderPriority.STAT)
                        .primaryDepartment(LisDepartment.HEMATOLOGY).build()));
        when(specimenRepository.findById("spc-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").build()));
        when(worklistRepository.save(any(LabWorklistItem.class))).thenAnswer(inv -> inv.getArgument(0));

        LabWorklistItem item = service.enqueueWorklistItem("ord-1", "spc-1", "cbc", null);
        assertEquals(LisDepartment.HEMATOLOGY, item.getDepartment());
        assertEquals(OrderPriority.STAT, item.getPriority());
        assertEquals(LisProcessingStage.ACCESSIONED, item.getStage());
    }

    @Test
    void getWorklist_filtersByDepartmentAndStage() {
        when(worklistRepository.findByDepartmentAndStage(eq(LisDepartment.BIOCHEMISTRY), eq(LisProcessingStage.ANALYZING), any()))
                .thenReturn(new PageImpl<>(List.of(LabWorklistItem.builder().id("w-1").build())));
        assertEquals(1, service.getWorklist(LisDepartment.BIOCHEMISTRY, LisProcessingStage.ANALYZING, PageRequest.of(0, 10)).getTotalElements());
    }
}

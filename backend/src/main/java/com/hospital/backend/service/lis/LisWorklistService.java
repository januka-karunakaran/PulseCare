package com.hospital.backend.service.lis;

import com.hospital.backend.enums.OrderPriority;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.enums.lis.LisProcessingStage;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.lis.LabWorklistItem;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabWorklistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LisWorklistService {

    private final LabWorklistItemRepository worklistRepository;
    private final LabOrderRepository orderRepository;
    private final LabSpecimenRepository specimenRepository;

    public LabWorklistItem enqueueWorklistItem(String orderId, String specimenId, String testCode, LisDepartment department) {
        LabOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab order not found: " + orderId));
        LabSpecimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + specimenId));
        Instant now = Instant.now();
        return worklistRepository.save(LabWorklistItem.builder()
                .labOrderId(order.getId())
                .specimenId(specimen.getId())
                .patientId(order.getPatientId())
                .testCode(testCode != null ? testCode.trim().toUpperCase() : null)
                .department(department != null ? department : (order.getPrimaryDepartment() != null ? order.getPrimaryDepartment() : LisDepartment.GENERAL))
                .priority(order.getPriority() != null ? order.getPriority() : OrderPriority.ROUTINE)
                .stage(LisProcessingStage.ACCESSIONED)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public Page<LabWorklistItem> getWorklist(LisDepartment department, LisProcessingStage stage, Pageable pageable) {
        if (department != null && stage != null) {
            return worklistRepository.findByDepartmentAndStage(department, stage, pageable);
        }
        if (department != null) {
            return worklistRepository.findByDepartment(department, pageable);
        }
        return worklistRepository.findAll(pageable);
    }
}

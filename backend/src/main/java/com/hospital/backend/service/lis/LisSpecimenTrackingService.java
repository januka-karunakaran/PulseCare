package com.hospital.backend.service.lis;

import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LisSpecimenTrackingService {

    private final LabSpecimenRepository specimenRepository;
    private final LabOrderRepository orderRepository;
    private final LabSpecimenEventRepository eventRepository;
    private final AuthorizationService authz;

    public LabSpecimen getSpecimen(String specimenId) {
        LabSpecimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + specimenId));
        if (!authz.canAccessPatient(specimen.getPatientId())) {
            throw new AccessDeniedException("Access denied to specimen");
        }
        return specimen;
    }

    public List<LabSpecimenEvent> getEvents(String specimenId) {
        LabSpecimen specimen = getSpecimen(specimenId);
        return eventRepository.findBySpecimenIdOrderByOccurredAtDesc(specimen.getId());
    }

    public List<LabSpecimen> getByOrder(String orderId) {
        LabOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Lab order not found: " + orderId));
        if (!authz.canAccessPatient(order.getPatientId())) {
            throw new AccessDeniedException("Access denied to order specimens");
        }
        return specimenRepository.findByLabOrderId(orderId);
    }

    public List<LabSpecimen> getByPatient(String patientId) {
        if (!authz.canAccessPatient(patientId)) {
            throw new AccessDeniedException("Access denied to patient specimens");
        }
        return specimenRepository.findByPatientId(patientId);
    }
}

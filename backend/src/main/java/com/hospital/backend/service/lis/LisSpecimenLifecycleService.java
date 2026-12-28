package com.hospital.backend.service.lis;

import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabSpecimenEvent;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.LabSpecimenEventRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LisSpecimenLifecycleService {

    private static final Map<SpecimenStatus, Set<SpecimenStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(SpecimenStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(SpecimenStatus.PENDING, EnumSet.of(SpecimenStatus.COLLECTED, SpecimenStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(SpecimenStatus.COLLECTED, EnumSet.of(SpecimenStatus.RECEIVED, SpecimenStatus.ACCESSIONED, SpecimenStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(SpecimenStatus.RECEIVED, EnumSet.of(SpecimenStatus.ACCESSIONED, SpecimenStatus.IN_PROCESS, SpecimenStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(SpecimenStatus.ACCESSIONED, EnumSet.of(SpecimenStatus.IN_PROCESS, SpecimenStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(SpecimenStatus.IN_PROCESS, EnumSet.of(SpecimenStatus.COMPLETED, SpecimenStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(SpecimenStatus.REJECTED, EnumSet.of(SpecimenStatus.RECOLLECTED));
        ALLOWED_TRANSITIONS.put(SpecimenStatus.RECOLLECTED, EnumSet.noneOf(SpecimenStatus.class));
        ALLOWED_TRANSITIONS.put(SpecimenStatus.COMPLETED, EnumSet.noneOf(SpecimenStatus.class));
    }

    private final LabSpecimenRepository specimenRepository;
    private final LabSpecimenEventRepository eventRepository;
    private final AuthorizationService authz;

    public LabSpecimen transitionStatus(String specimenId, SpecimenStatus targetStatus, String notes) {
        LabSpecimen specimen = specimenRepository.findById(specimenId)
                .orElseThrow(() -> new ResourceNotFoundException("Specimen not found: " + specimenId));
        SpecimenStatus current = specimen.getCollectionStatus();
        Set<SpecimenStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(SpecimenStatus.class));
        if (!allowed.contains(targetStatus)) {
            throw new BadRequestException("Invalid specimen transition from " + current + " to " + targetStatus);
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        specimen.setCollectionStatus(targetStatus);
        if (targetStatus == SpecimenStatus.RECEIVED && specimen.getReceivedAt() == null) {
            specimen.setReceivedAt(now);
            specimen.setReceivedByUserId(actor.getId());
        }
        specimen.setUpdatedAt(now);
        LabSpecimen saved = specimenRepository.save(specimen);
        eventRepository.save(LabSpecimenEvent.builder()
                .specimenId(saved.getId())
                .labOrderId(saved.getLabOrderId())
                .patientId(saved.getPatientId())
                .fromStatus(current)
                .toStatus(targetStatus)
                .notes(notes)
                .actorUserId(actor.getId())
                .occurredAt(now)
                .build());
        return saved;
    }

    public List<LabSpecimenEvent> getSpecimenEvents(String specimenId) {
        return eventRepository.findBySpecimenIdOrderByOccurredAtDesc(specimenId);
    }
}

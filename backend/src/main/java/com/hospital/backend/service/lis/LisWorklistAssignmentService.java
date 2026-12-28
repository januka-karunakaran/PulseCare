package com.hospital.backend.service.lis;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.Role;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabWorklistAssignmentHistory;
import com.hospital.backend.model.lis.LabWorklistItem;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.repository.lis.LabWorklistAssignmentHistoryRepository;
import com.hospital.backend.repository.lis.LabWorklistItemRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LisWorklistAssignmentService {

    private static final Set<Role> ELIGIBLE_ROLES = EnumSet.of(Role.ADMIN, Role.LAB_TECH, Role.DOCTOR);

    private final LabWorklistItemRepository worklistRepository;
    private final LabWorklistAssignmentHistoryRepository assignmentHistoryRepository;
    private final UserRepository userRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    public LabWorklistItem assignWorklistItem(String itemId, String assigneeUserId, String reason) {
        LabWorklistItem item = worklistRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Worklist item not found: " + itemId));
        User assignee = userRepository.findById(assigneeUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignee user not found: " + assigneeUserId));
        if (!ELIGIBLE_ROLES.contains(assignee.getRole())) {
            throw new BadRequestException("User role " + assignee.getRole() + " cannot be assigned laboratory worklist items");
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        String previousAssignee = item.getAssignedToUserId();
        item.setAssignedToUserId(assignee.getId());
        item.setAssignedAt(now);
        item.setUpdatedAt(now);
        LabWorklistItem saved = worklistRepository.save(item);

        assignmentHistoryRepository.save(LabWorklistAssignmentHistory.builder()
                .worklistItemId(saved.getId())
                .previousAssigneeUserId(previousAssignee)
                .newAssigneeUserId(assignee.getId())
                .assignedByUserId(actor.getId())
                .reason(reason)
                .assignedAt(now)
                .build());
        auditService.audit(saved.getPatientId(), "LabWorklistItem", saved.getId(),
                ClinicalAuditAction.LIS_WORKLIST_ASSIGNED, "SUCCESS", null,
                "Assigned worklist item to " + assignee.getId());
        return saved;
    }

    public List<LabWorklistAssignmentHistory> getAssignmentHistory(String itemId) {
        return assignmentHistoryRepository.findByWorklistItemIdOrderByAssignedAtDesc(itemId);
    }
}

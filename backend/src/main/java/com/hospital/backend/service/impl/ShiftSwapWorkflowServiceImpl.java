package com.hospital.backend.service.impl;

import com.hospital.backend.dto.rostering.CreateShiftSwapRequest;
import com.hospital.backend.dto.rostering.ShiftConflictResult;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.RosterPeriodStatus;
import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.enums.ShiftSwapStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.RosterPeriod;
import com.hospital.backend.model.ShiftAssignment;
import com.hospital.backend.model.ShiftSwapRequest;
import com.hospital.backend.model.StaffProfile;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.RosterPeriodRepository;
import com.hospital.backend.repository.ShiftAssignmentRepository;
import com.hospital.backend.repository.ShiftSwapRequestRepository;
import com.hospital.backend.repository.StaffProfileRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ShiftRosterService;
import com.hospital.backend.service.ShiftSwapWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShiftSwapWorkflowServiceImpl implements ShiftSwapWorkflowService {

    private final RosterPeriodRepository periodRepository;
    private final ShiftAssignmentRepository assignmentRepository;
    private final ShiftSwapRequestRepository swapRepository;
    private final StaffProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ShiftRosterService rosterService;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public RosterPeriod publishRosterPeriod(String rosterPeriodId, String publishedByUserId) {
        RosterPeriod period = periodRepository.findById(rosterPeriodId)
                .orElseThrow(() -> new ResourceNotFoundException("Roster period not found: " + rosterPeriodId));

        if (period.getStatus() == RosterPeriodStatus.PUBLISHED) {
            throw new IllegalStateException("Roster period is already published");
        }

        period.setStatus(RosterPeriodStatus.PUBLISHED);
        period.setPublishedByUserId(publishedByUserId);
        period.setPublishedAt(Instant.now());
        period.setUpdatedAt(Instant.now());

        RosterPeriod saved = periodRepository.save(period);
        auditService.audit(null, "ROSTER_PERIOD", saved.getId(),
                ClinicalAuditAction.ROSTER_PUBLISHED, "SUCCESS", null,
                "Roster period " + period.getName() + " published for department " + period.getDepartment());
        return saved;
    }

    @Override
    @Transactional
    public ShiftSwapRequest initiateSwapRequest(String requestorUserId, CreateShiftSwapRequest request) {
        ShiftAssignment requestorShift = assignmentRepository.findById(request.getRequestorShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Requestor shift not found: " + request.getRequestorShiftId()));

        if (!requestorShift.getUserId().equals(requestorUserId)) {
            throw new IllegalArgumentException("Cannot initiate swap for a shift that does not belong to you");
        }
        if (requestorShift.getStatus() != ShiftAssignmentStatus.SCHEDULED) {
            throw new IllegalStateException("Only SCHEDULED shifts can be swapped. Current: " + requestorShift.getStatus());
        }

        ShiftAssignment targetShift = assignmentRepository.findById(request.getTargetShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Target shift not found: " + request.getTargetShiftId()));

        if (targetShift.getStatus() != ShiftAssignmentStatus.SCHEDULED) {
            throw new IllegalStateException("Target shift is not SCHEDULED. Current: " + targetShift.getStatus());
        }
        if (targetShift.getUserId().equals(requestorUserId)) {
            throw new IllegalArgumentException("Cannot swap shifts with yourself");
        }

        StaffProfile requestorProfile = profileRepository.findByUserId(requestorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Requestor staff profile not found"));
        StaffProfile targetProfile = profileRepository.findByUserId(targetShift.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Target staff profile not found"));

        // Validate reciprocal role qualification
        if (requestorProfile.getRole() != targetProfile.getRole()) {
            throw new IllegalStateException(String.format("Cannot swap shifts across different roles (%s vs %s)",
                    requestorProfile.getRole(), targetProfile.getRole()));
        }

        ShiftSwapRequest swap = ShiftSwapRequest.builder()
                .rosterPeriodId(requestorShift.getRosterPeriodId())
                .requestorShiftId(requestorShift.getId())
                .requestorUserId(requestorUserId)
                .requestorName(requestorProfile.getFullName())
                .targetShiftId(targetShift.getId())
                .targetUserId(targetProfile.getUserId())
                .targetName(targetProfile.getFullName())
                .reason(request.getReason())
                .status(ShiftSwapStatus.REQUESTED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        ShiftSwapRequest saved = swapRepository.save(swap);
        auditService.audit(null, "SHIFT_SWAP", saved.getId(),
                ClinicalAuditAction.SHIFT_SWAP_REQUESTED, "SUCCESS", null,
                String.format("Swap requested between %s and %s", requestorProfile.getFullName(), targetProfile.getFullName()));
        return saved;
    }

    @Override
    @Transactional
    public ShiftSwapRequest peerAcceptSwap(String swapRequestId, String targetUserId) {
        ShiftSwapRequest swap = swapRepository.findById(swapRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Swap request not found: " + swapRequestId));

        if (!swap.getTargetUserId().equals(targetUserId)) {
            throw new IllegalArgumentException("Only the targeted staff member can accept this shift swap");
        }
        if (swap.getStatus() != ShiftSwapStatus.REQUESTED) {
            throw new IllegalStateException("Swap is not in REQUESTED status. Current: " + swap.getStatus());
        }

        swap.setStatus(ShiftSwapStatus.PEER_ACCEPTED);
        swap.setPeerRespondedAt(Instant.now());
        swap.setUpdatedAt(Instant.now());

        return swapRepository.save(swap);
    }

    @Override
    @Transactional
    public ShiftSwapRequest peerRejectSwap(String swapRequestId, String targetUserId, String reason) {
        ShiftSwapRequest swap = swapRepository.findById(swapRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Swap request not found: " + swapRequestId));

        if (!swap.getTargetUserId().equals(targetUserId)) {
            throw new IllegalArgumentException("Only the targeted staff member can reject this shift swap");
        }
        if (swap.getStatus() != ShiftSwapStatus.REQUESTED) {
            throw new IllegalStateException("Swap is not in REQUESTED status. Current: " + swap.getStatus());
        }

        swap.setStatus(ShiftSwapStatus.REJECTED);
        swap.setRejectionReason(reason);
        swap.setPeerRespondedAt(Instant.now());
        swap.setUpdatedAt(Instant.now());

        return swapRepository.save(swap);
    }

    @Override
    @Transactional
    public ShiftSwapRequest managerApproveSwap(String swapRequestId, String managerUserId) {
        ShiftSwapRequest swap = swapRepository.findById(swapRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Swap request not found: " + swapRequestId));

        if (swap.getStatus() != ShiftSwapStatus.PEER_ACCEPTED) {
            throw new IllegalStateException("Swap must be PEER_ACCEPTED before manager approval. Current: " + swap.getStatus());
        }

        User manager = userRepository.findById(managerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager user not found: " + managerUserId));

        ShiftAssignment reqShift = assignmentRepository.findById(swap.getRequestorShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Requestor shift not found"));
        ShiftAssignment tarShift = assignmentRepository.findById(swap.getTargetShiftId())
                .orElseThrow(() -> new ResourceNotFoundException("Target shift not found"));

        // Validate reciprocal conflict safety before final swap execution
        ShiftConflictResult reqConflict = rosterService.validateShiftConflicts(
                swap.getRequestorUserId(), tarShift.getDate(), tarShift.getStartDateTime(), tarShift.getEndDateTime());
        if (reqConflict.isHasConflict()) {
            throw new IllegalStateException("Requestor has conflict on swapped shift: " +
                    String.join("; ", reqConflict.getConflictReasons()));
        }

        ShiftConflictResult tarConflict = rosterService.validateShiftConflicts(
                swap.getTargetUserId(), reqShift.getDate(), reqShift.getStartDateTime(), reqShift.getEndDateTime());
        if (tarConflict.isHasConflict()) {
            throw new IllegalStateException("Target staff has conflict on swapped shift: " +
                    String.join("; ", tarConflict.getConflictReasons()));
        }

        // Execute reciprocal swap atomically
        String origReqUserId = reqShift.getUserId();
        String origReqEmpCode = reqShift.getEmployeeCode();
        String origReqName = reqShift.getStaffName();

        reqShift.setUserId(tarShift.getUserId());
        reqShift.setEmployeeCode(tarShift.getEmployeeCode());
        reqShift.setStaffName(tarShift.getStaffName());
        reqShift.setUpdatedAt(Instant.now());

        tarShift.setUserId(origReqUserId);
        tarShift.setEmployeeCode(origReqEmpCode);
        tarShift.setStaffName(origReqName);
        tarShift.setUpdatedAt(Instant.now());

        assignmentRepository.save(reqShift);
        assignmentRepository.save(tarShift);

        swap.setStatus(ShiftSwapStatus.MANAGER_APPROVED);
        swap.setManagerUserId(managerUserId);
        swap.setManagerName(manager.getFullName());
        swap.setManagerApprovedAt(Instant.now());
        swap.setUpdatedAt(Instant.now());

        ShiftSwapRequest saved = swapRepository.save(swap);
        auditService.audit(null, "SHIFT_SWAP", saved.getId(),
                ClinicalAuditAction.SHIFT_SWAP_APPROVED, "SUCCESS", null,
                "Shift swap approved and executed between " + origReqName + " and " + reqShift.getStaffName());
        return saved;
    }

    @Override
    @Transactional
    public ShiftSwapRequest managerRejectSwap(String swapRequestId, String managerUserId, String reason) {
        ShiftSwapRequest swap = swapRepository.findById(swapRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Swap request not found: " + swapRequestId));

        swap.setStatus(ShiftSwapStatus.REJECTED);
        swap.setRejectionReason(reason);
        swap.setManagerUserId(managerUserId);
        swap.setUpdatedAt(Instant.now());

        return swapRepository.save(swap);
    }

    @Override
    public Page<ShiftSwapRequest> getMySwapRequests(String userId, Pageable pageable) {
        return swapRepository.findByRequestorUserId(userId, pageable);
    }

    @Override
    public Page<ShiftSwapRequest> getPendingSwapsForManager(String rosterPeriodId, Pageable pageable) {
        return swapRepository.findByRosterPeriodIdAndStatus(rosterPeriodId, ShiftSwapStatus.PEER_ACCEPTED, pageable);
    }
}

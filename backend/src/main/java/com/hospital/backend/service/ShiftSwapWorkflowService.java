package com.hospital.backend.service;

import com.hospital.backend.dto.rostering.CreateShiftSwapRequest;
import com.hospital.backend.model.RosterPeriod;
import com.hospital.backend.model.ShiftSwapRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ShiftSwapWorkflowService {

    RosterPeriod publishRosterPeriod(String rosterPeriodId, String publishedByUserId);

    ShiftSwapRequest initiateSwapRequest(String requestorUserId, CreateShiftSwapRequest request);

    ShiftSwapRequest peerAcceptSwap(String swapRequestId, String targetUserId);

    ShiftSwapRequest peerRejectSwap(String swapRequestId, String targetUserId, String reason);

    ShiftSwapRequest managerApproveSwap(String swapRequestId, String managerUserId);

    ShiftSwapRequest managerRejectSwap(String swapRequestId, String managerUserId, String reason);

    Page<ShiftSwapRequest> getMySwapRequests(String userId, Pageable pageable);

    Page<ShiftSwapRequest> getPendingSwapsForManager(String rosterPeriodId, Pageable pageable);
}

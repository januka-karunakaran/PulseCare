package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.dto.rostering.CreateShiftSwapRequest;
import com.hospital.backend.model.RosterPeriod;
import com.hospital.backend.model.ShiftSwapRequest;
import com.hospital.backend.model.User;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ShiftSwapWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/rostering/swaps")
@RequiredArgsConstructor
public class ShiftSwapController {

    private final ShiftSwapWorkflowService swapWorkflowService;
    private final AuthorizationService authz;

    @PutMapping("/periods/{rosterPeriodId}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<RosterPeriod>> publishRosterPeriod(
            @PathVariable String rosterPeriodId) {
        User user = authz.getCurrentUser();
        RosterPeriod published = swapWorkflowService.publishRosterPeriod(rosterPeriodId, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Roster period published successfully", published));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ShiftSwapRequest>> initiateSwap(
            @Valid @RequestBody CreateShiftSwapRequest request) {
        User user = authz.getCurrentUser();
        ShiftSwapRequest swap = swapWorkflowService.initiateSwapRequest(user.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Shift swap request initiated", swap));
    }

    @PutMapping("/{id}/peer-accept")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ShiftSwapRequest>> peerAccept(@PathVariable String id) {
        User user = authz.getCurrentUser();
        ShiftSwapRequest accepted = swapWorkflowService.peerAcceptSwap(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Shift swap accepted by peer", accepted));
    }

    @PutMapping("/{id}/peer-reject")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ShiftSwapRequest>> peerReject(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        User user = authz.getCurrentUser();
        String reason = body.getOrDefault("reason", "Declined by peer");
        ShiftSwapRequest rejected = swapWorkflowService.peerRejectSwap(id, user.getId(), reason);
        return ResponseEntity.ok(ApiResponse.success("Shift swap declined", rejected));
    }

    @PutMapping("/{id}/manager-approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<ShiftSwapRequest>> managerApprove(@PathVariable String id) {
        User user = authz.getCurrentUser();
        ShiftSwapRequest approved = swapWorkflowService.managerApproveSwap(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Shift swap approved and executed by manager", approved));
    }

    @PutMapping("/{id}/manager-reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<ShiftSwapRequest>> managerReject(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        User user = authz.getCurrentUser();
        String reason = body.getOrDefault("reason", "Manager administrative rejection");
        ShiftSwapRequest rejected = swapWorkflowService.managerRejectSwap(id, user.getId(), reason);
        return ResponseEntity.ok(ApiResponse.success("Shift swap rejected by manager", rejected));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ShiftSwapRequest>>> getMySwaps(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User user = authz.getCurrentUser();
        Page<ShiftSwapRequest> swaps = swapWorkflowService.getMySwapRequests(user.getId(), PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("My shift swaps retrieved", swaps));
    }

    @GetMapping("/pending/period/{rosterPeriodId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL_ADMIN')")
    public ResponseEntity<ApiResponse<Page<ShiftSwapRequest>>> getPendingSwaps(
            @PathVariable String rosterPeriodId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ShiftSwapRequest> swaps = swapWorkflowService.getPendingSwapsForManager(rosterPeriodId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Pending manager swaps retrieved", swaps));
    }
}

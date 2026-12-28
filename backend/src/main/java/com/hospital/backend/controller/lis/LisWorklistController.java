package com.hospital.backend.controller.lis;

import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.enums.lis.LisProcessingStage;
import com.hospital.backend.model.lis.LabWorklistAssignmentHistory;
import com.hospital.backend.model.lis.LabWorklistItem;
import com.hospital.backend.service.lis.LisWorklistAssignmentService;
import com.hospital.backend.service.lis.LisWorklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/worklist")
@RequiredArgsConstructor
public class LisWorklistController {

    private final LisWorklistService worklistService;
    private final LisWorklistAssignmentService assignmentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabWorklistItem> enqueue(
            @RequestParam String orderId,
            @RequestParam String specimenId,
            @RequestParam(required = false) String testCode,
            @RequestParam(required = false) LisDepartment department
    ) {
        return new ResponseEntity<>(worklistService.enqueueWorklistItem(orderId, specimenId, testCode, department), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<Page<LabWorklistItem>> getWorklist(
            @RequestParam(required = false) LisDepartment department,
            @RequestParam(required = false) LisProcessingStage stage,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy
    ) {
        return ResponseEntity.ok(worklistService.getWorklist(
                department, stage, PageRequest.of(page, size, Sort.by(sortBy).descending())));
    }

    @PostMapping("/{itemId}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabWorklistItem> assignWorklistItem(
            @PathVariable String itemId,
            @RequestParam String assigneeUserId,
            @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(assignmentService.assignWorklistItem(itemId, assigneeUserId, reason));
    }

    @GetMapping("/{itemId}/assignments")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<LabWorklistAssignmentHistory>> getAssignmentHistory(@PathVariable String itemId) {
        return ResponseEntity.ok(assignmentService.getAssignmentHistory(itemId));
    }
}

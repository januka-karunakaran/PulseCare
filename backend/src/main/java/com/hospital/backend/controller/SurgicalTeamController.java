package com.hospital.backend.controller;

import com.hospital.backend.dto.or.AssignSurgicalTeamRequest;
import com.hospital.backend.model.SurgicalTeamAssignment;
import com.hospital.backend.service.SurgicalTeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/or/team")
@RequiredArgsConstructor
public class SurgicalTeamController {

    private final SurgicalTeamService surgicalTeamService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<SurgicalTeamAssignment> assignMember(
            @Valid @RequestBody AssignSurgicalTeamRequest request,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED).body(surgicalTeamService.assignMember(request, actor));
    }

    @PostMapping("/{assignmentId}/verify-credential")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SurgicalTeamAssignment> verifyCredential(
            @PathVariable String assignmentId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(surgicalTeamService.verifyCredential(assignmentId, actor));
    }

    @GetMapping("/case/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<List<SurgicalTeamAssignment>> listCaseTeam(@PathVariable String caseId) {
        return ResponseEntity.ok(surgicalTeamService.listCaseTeam(caseId));
    }
}

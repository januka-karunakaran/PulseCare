package com.hospital.backend.controller;

import com.hospital.backend.enums.IntraopEventType;
import com.hospital.backend.model.IntraopTimelineEvent;
import com.hospital.backend.service.IntraopTimelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/or/timeline")
@RequiredArgsConstructor
public class IntraopTimelineController {

    private final IntraopTimelineService timelineService;

    @PostMapping("/{caseId}/events")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IntraopTimelineEvent> appendEvent(
            @PathVariable String caseId,
            @RequestParam IntraopEventType eventType,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(timelineService.appendEvent(caseId, eventType, notes, idempotencyKey, actor));
    }

    @GetMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<List<IntraopTimelineEvent>> getTimeline(@PathVariable String caseId) {
        return ResponseEntity.ok(timelineService.getTimeline(caseId));
    }
}

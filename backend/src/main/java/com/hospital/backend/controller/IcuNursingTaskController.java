package com.hospital.backend.controller;

import com.hospital.backend.model.IcuNursingTask;
import com.hospital.backend.service.IcuNursingTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/nursing-tasks")
@RequiredArgsConstructor
public class IcuNursingTaskController {

    private final IcuNursingTaskService taskService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuNursingTask> create(
            @PathVariable String encounterId,
            @RequestParam String title,
            @RequestParam String assignedNurseId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(encounterId, title, assignedNurseId));
    }

    @PostMapping("/{taskId}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuNursingTask> complete(@PathVariable String taskId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(taskService.completeTask(taskId, actor));
    }
}

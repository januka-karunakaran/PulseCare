package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.dto.coordination.CreateClinicalTaskRequest;
import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.ClinicalTask;
import com.hospital.backend.model.User;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalTaskService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coordination/tasks")
@RequiredArgsConstructor
public class ClinicalTaskController {

    private final ClinicalTaskService taskService;
    private final AuthorizationService authz;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<ApiResponse<ClinicalTask>> createTask(
            @Valid @RequestBody CreateClinicalTaskRequest request) {
        User user = authz.getCurrentUser();
        ClinicalTask task = taskService.createTask(user.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Clinical task created", task));
    }

    @PutMapping("/{id}/claim")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<ApiResponse<ClinicalTask>> claimTask(@PathVariable String id) {
        User user = authz.getCurrentUser();
        ClinicalTask claimed = taskService.claimTask(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Clinical task claimed", claimed));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<ApiResponse<ClinicalTask>> completeTask(
            @PathVariable String id,
            @RequestBody(required = false) Map<String, String> body) {
        User user = authz.getCurrentUser();
        String notes = body != null ? body.get("notes") : null;
        ClinicalTask completed = taskService.completeTask(id, user.getId(), notes);
        return ResponseEntity.ok(ApiResponse.success("Clinical task completed", completed));
    }

    @GetMapping("/queue/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<ApiResponse<Page<ClinicalTask>>> getRoleQueue(
            @PathVariable StaffRole role,
            @RequestParam(required = false) ClinicalTaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ClinicalTask> tasks = taskService.getRoleQueue(role, status, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Role queue retrieved", tasks));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<ClinicalTask>>> getMyTasks(
            @RequestParam(required = false) ClinicalTaskStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        User user = authz.getCurrentUser();
        Page<ClinicalTask> tasks = taskService.getMyTasks(user.getId(), status, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("My clinical tasks retrieved", tasks));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('ADMIN') or @authz.canAccessPatient(#patientId)")
    public ResponseEntity<ApiResponse<List<ClinicalTask>>> getPatientTasks(@PathVariable String patientId) {
        List<ClinicalTask> tasks = taskService.getPatientTasks(patientId);
        return ResponseEntity.ok(ApiResponse.success("Patient clinical tasks retrieved", tasks));
    }
}

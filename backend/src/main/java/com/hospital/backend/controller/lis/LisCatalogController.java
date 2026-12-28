package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lab.CreateLabTestRequest;
import com.hospital.backend.dto.lab.UpdateLabTestRequest;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.lis.LabTestCatalogHistory;
import com.hospital.backend.service.lis.LisCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/catalog")
@RequiredArgsConstructor
public class LisCatalogController {

    private final LisCatalogService catalogService;

    @PostMapping("/tests")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabTestDefinition> createTest(@Valid @RequestBody CreateLabTestRequest request) {
        return new ResponseEntity<>(catalogService.createTest(request), HttpStatus.CREATED);
    }

    @PutMapping("/tests/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabTestDefinition> updateTest(
            @PathVariable String id,
            @Valid @RequestBody UpdateLabTestRequest request
    ) {
        return ResponseEntity.ok(catalogService.updateTest(id, request));
    }

    @PostMapping("/tests/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabTestDefinition> activateTest(@PathVariable String id) {
        return ResponseEntity.ok(catalogService.setTestActive(id, true));
    }

    @PostMapping("/tests/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabTestDefinition> deactivateTest(@PathVariable String id) {
        return ResponseEntity.ok(catalogService.setTestActive(id, false));
    }

    @GetMapping("/departments/{department}/tests")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<LabTestDefinition>> getByDepartment(@PathVariable LisDepartment department) {
        return ResponseEntity.ok(catalogService.getByDepartment(department));
    }

    @GetMapping("/tests/{id}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<LabTestCatalogHistory>> getHistory(@PathVariable String id) {
        return ResponseEntity.ok(catalogService.getCatalogHistory(id));
    }
}

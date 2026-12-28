package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.LabTurnaroundSummaryDto;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.service.lis.LisTurnaroundTimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/lis/analytics")
@RequiredArgsConstructor
public class LisTurnaroundTimeController {

    private final LisTurnaroundTimeService tatService;

    @GetMapping("/tat")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<LabTurnaroundSummaryDto> getTatSummary(
            @RequestParam(required = false) LisDepartment department,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return ResponseEntity.ok(tatService.calculateSummary(department, from, to));
    }
}

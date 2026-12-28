package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.LisEnterResultRequest;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.service.lis.LisResultEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lis/results")
@RequiredArgsConstructor
public class LisResultController {

    private final LisResultEntryService entryService;

    @PostMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<LabResult> enterResult(
            @PathVariable String orderId,
            @Valid @RequestBody LisEnterResultRequest request
    ) {
        return new ResponseEntity<>(entryService.enterResult(orderId, request), HttpStatus.CREATED);
    }
}

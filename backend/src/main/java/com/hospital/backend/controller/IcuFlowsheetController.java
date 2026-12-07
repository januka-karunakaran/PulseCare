package com.hospital.backend.controller;

import com.hospital.backend.dto.icu.IcuFlowsheetWindowDTO;
import com.hospital.backend.service.IcuFlowsheetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/icu/flowsheets")
@RequiredArgsConstructor
public class IcuFlowsheetController {

    private final IcuFlowsheetService flowsheetService;

    @GetMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuFlowsheetWindowDTO> getWindow(@PathVariable String encounterId) {
        return ResponseEntity.ok(flowsheetService.getWindow(encounterId));
    }
}

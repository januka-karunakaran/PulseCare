package com.hospital.backend.controller.supplychain;

import com.hospital.backend.dto.supplychain.ReorderSuggestionDTO;
import com.hospital.backend.service.supplychain.ReorderSuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supply-chain/reorder-suggestions")
@RequiredArgsConstructor
public class ReorderSuggestionController {

    private final ReorderSuggestionService reorderSuggestionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PHARMACIST', 'LAB_TECH')")
    public ResponseEntity<List<ReorderSuggestionDTO>> list(
            @RequestHeader(value = "X-Facility-Id", required = false, defaultValue = "DEFAULT") String facilityId,
            @RequestParam(required = false) String locationId) {
        return ResponseEntity.ok(reorderSuggestionService.generateSuggestions(facilityId, locationId));
    }
}

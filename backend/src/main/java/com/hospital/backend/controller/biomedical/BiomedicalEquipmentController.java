package com.hospital.backend.controller.biomedical;

import com.hospital.backend.model.biomedical.BiomedicalEquipment;
import com.hospital.backend.service.biomedical.BiomedicalEquipmentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/biomedical/equipment")
@RequiredArgsConstructor
public class BiomedicalEquipmentController {

    private final BiomedicalEquipmentService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','BIOMEDICAL_ENGINEER')")
    public BiomedicalEquipment register(@RequestBody BiomedicalEquipment eq) {
        return service.register(eq);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','BIOMEDICAL_ENGINEER','TECHNICIAN')")
    public List<BiomedicalEquipment> list(@RequestParam(defaultValue = "DEFAULT") String facilityId) {
        return service.listByFacility(facilityId);
    }
}

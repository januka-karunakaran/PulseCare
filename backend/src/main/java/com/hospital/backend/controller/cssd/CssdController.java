package com.hospital.backend.controller.cssd;

import com.hospital.backend.model.cssd.CssdInstrumentTray;
import com.hospital.backend.service.cssd.CssdTrayRegistryService;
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
@RequestMapping("/api/cssd/trays")
@RequiredArgsConstructor
public class CssdController {

    private final CssdTrayRegistryService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CSSD_STAFF','CSSD_SUPERVISOR')")
    public CssdInstrumentTray register(@RequestBody CssdInstrumentTray tray) {
        return service.registerTray(tray);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','CSSD_STAFF','CSSD_SUPERVISOR')")
    public List<CssdInstrumentTray> list(@RequestParam(defaultValue = "DEFAULT") String facilityId) {
        return service.listByFacility(facilityId);
    }
}

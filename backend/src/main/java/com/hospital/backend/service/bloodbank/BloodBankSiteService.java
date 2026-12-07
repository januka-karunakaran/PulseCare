package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankSite;
import com.hospital.backend.repository.bloodbank.BloodBankSiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BloodBankSiteService {
    private final BloodBankSiteRepository siteRepository;

    public BloodBankSite createSite(BloodBankSite site) {
        return siteRepository.save(site);
    }

    public List<BloodBankSite> getSitesForFacility(String facilityId) {
        return siteRepository.findByFacilityId(facilityId);
    }

    public BloodBankSite getSiteScoped(String siteCode, String callerFacilityId) {
        BloodBankSite site = siteRepository.findBySiteCode(siteCode)
            .orElseThrow(() -> new IllegalArgumentException("Site not found: " + siteCode));
        if (!site.getFacilityId().equals(callerFacilityId)) {
            throw new SecurityException("Cross-facility blood bank access denied");
        }
        return site;
    }
}

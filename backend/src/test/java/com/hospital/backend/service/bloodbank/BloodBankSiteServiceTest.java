package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankSite;
import com.hospital.backend.repository.bloodbank.BloodBankSiteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodBankSiteServiceTest {
    @Mock
    private BloodBankSiteRepository siteRepository;

    @InjectMocks
    private BloodBankSiteService service;

    @Test
    void deniesCrossFacilityAccess() {
        BloodBankSite site = new BloodBankSite();
        site.setSiteCode("BB-MAIN");
        site.setFacilityId("FAC-1");
        when(siteRepository.findBySiteCode("BB-MAIN")).thenReturn(Optional.of(site));

        assertThrows(SecurityException.class, () -> service.getSiteScoped("BB-MAIN", "FAC-2"));
    }
}

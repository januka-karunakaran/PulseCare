package com.hospital.backend.repository.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankSite;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface BloodBankSiteRepository extends MongoRepository<BloodBankSite, String> {
    List<BloodBankSite> findByFacilityId(String facilityId);
    Optional<BloodBankSite> findBySiteCode(String siteCode);
}

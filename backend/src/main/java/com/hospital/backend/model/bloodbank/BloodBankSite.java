package com.hospital.backend.model.bloodbank;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "blood_bank_sites")
public class BloodBankSite {
    @Id
    private String id;

    @Indexed(unique = true)
    private String siteCode;

    @Indexed
    private String facilityId;

    private String name;
    private List<String> storageLocations;
    private List<String> authorizedStaffIds;
    private boolean active = true;
}

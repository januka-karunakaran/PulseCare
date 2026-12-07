package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "icu_safety_checklists")
public class IcuSafetyChecklist {
    @Id
    private String id;
    @Indexed
    private String encounterId;
    private String bundleName;
    private String policyVersion;
    private List<String> attestedItems;
    private String signedBy;
    private Instant signedAt;
}

package com.hospital.backend.model;

import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.enums.lis.LisSpecimenRejectionCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lab_specimens")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lab_specimen_order_status_idx", def = "{'labOrderId': 1, 'collectionStatus': 1}"),
        @CompoundIndex(name = "lab_specimen_patient_idx", def = "{'patientId': 1}")
})
public class LabSpecimen {

    @Id
    private String id;

    @Indexed(unique = true)
    private String specimenNumber;

    private String labOrderId;

    private String patientId;

    private String encounterId;

    private String specimenType;

    private String sourceSite;

    private String containerType;

    @Indexed(unique = true, sparse = true)
    private String barcodeValue;

    @Indexed(unique = true, sparse = true)
    private String accessionNumber;

    private LisDepartment department;

    private SpecimenStatus collectionStatus;

    private Instant collectedAt;

    private String collectedByUserId;

    private Instant receivedAt;

    private String receivedByUserId;

    private Instant accessionedAt;

    private String accessionedByUserId;

    private Instant rejectedAt;

    private String rejectedByUserId;

    private LisSpecimenRejectionCategory rejectionCategory;

    private String rejectionReason;

    private String replacedSpecimenId;

    private String replacementSpecimenId;

    private String notes;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}

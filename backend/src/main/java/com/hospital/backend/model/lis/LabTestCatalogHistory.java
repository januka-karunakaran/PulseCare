package com.hospital.backend.model.lis;

import com.hospital.backend.enums.lis.LisDepartment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lis_test_catalog_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_catalog_hist_test_idx", def = "{'testDefinitionId': 1, 'changedAt': -1}")
})
public class LabTestCatalogHistory {

    @Id
    private String id;

    private String testDefinitionId;

    private String testCode;

    private String action; // CREATED, UPDATED, ACTIVATED, DEACTIVATED

    private String testName;

    private LisDepartment department;

    private String specimenType;

    private String defaultUnit;

    private boolean active;

    private String changedByUserId;

    private Instant changedAt;
}

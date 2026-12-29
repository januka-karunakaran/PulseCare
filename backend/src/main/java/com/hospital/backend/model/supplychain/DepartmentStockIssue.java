package com.hospital.backend.model.supplychain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "sc_department_issues")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_iss_num_uidx", def = "{'facilityId': 1, 'issueNumber': 1}", unique = true),
        @CompoundIndex(name = "sc_iss_dept_idx", def = "{'facilityId': 1, 'requestingDepartment': 1, 'issuedAt': -1}")
})
public class DepartmentStockIssue {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String issueNumber;
    private String requestingDepartment;
    private String issuingLocationId;
    private String requestedByUserId;
    private String issuedByUserId;
    @Builder.Default
    private List<IssueLine> items = new ArrayList<>();
    @Builder.Default
    private String status = "ISSUED";
    private Instant issuedAt;
    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class IssueLine {
        private String itemId;
        private String sku;
        private String batchId;
        private BigDecimal quantity;
    }
}

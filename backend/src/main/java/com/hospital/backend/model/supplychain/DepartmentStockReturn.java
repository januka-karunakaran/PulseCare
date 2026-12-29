package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.supplychain.ReturnCondition;
import com.hospital.backend.enums.supplychain.ReturnDisposition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "sc_department_returns")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentStockReturn {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String originalIssueId;
    private String department;
    private String returnLocationId;
    private String itemId;
    private String sku;
    private String batchId;
    private BigDecimal returnedQuantity;
    private ReturnCondition condition;
    @Builder.Default
    private ReturnDisposition disposition = ReturnDisposition.PENDING_INSPECTION;
    private String inspectionNotes;
    private String returnedByUserId;
    private String inspectedByUserId;
    private Instant returnedAt;
    private Instant inspectedAt;
    @Version
    private Long version;
}

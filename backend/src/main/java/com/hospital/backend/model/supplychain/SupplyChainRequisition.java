package com.hospital.backend.model.supplychain;

import com.hospital.backend.enums.RequisitionPriority;
import com.hospital.backend.enums.RequisitionStatus;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "sc_requisitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_req_num_uidx", def = "{'facilityId': 1, 'requisitionNumber': 1}", unique = true),
        @CompoundIndex(name = "sc_req_dept_status_idx", def = "{'facilityId': 1, 'requestingDepartment': 1, 'status': 1}")
})
public class SupplyChainRequisition {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String requisitionNumber;
    private String requestingDepartment;
    private String targetLocationId;
    private String requestedByUserId;
    private String requestedByUserName;
    private String businessJustification;
    private LocalDate requiredByDate;
    @Builder.Default
    private RequisitionPriority priority = RequisitionPriority.ROUTINE;
    @Builder.Default
    private RequisitionStatus status = RequisitionStatus.DRAFT;
    @Builder.Default
    private List<RequisitionLineItem> items = new ArrayList<>();
    @Builder.Default
    private BigDecimal totalEstimatedCostLkr = BigDecimal.ZERO;
    @Builder.Default
    private List<ApprovalAuditEvent> approvalHistory = new ArrayList<>();
    private String approvedByUserId;
    private Instant approvedAt;
    private String rejectionReason;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RequisitionLineItem {
        private String itemId;
        private String sku;
        private String itemName;
        private BigDecimal requestedQuantity;
        private String unitCode;
        private BigDecimal estimatedUnitCostLkr;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ApprovalAuditEvent {
        private String stage;
        private String action;
        private String actorUserId;
        private String actorRole;
        private String notes;
        private Instant occurredAt;
    }
}

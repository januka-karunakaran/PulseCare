package com.hospital.backend.model;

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
import java.util.ArrayList;
import java.util.List;

@Document(collection = "pharmacy_purchase_requisitions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "pr_req_num_uidx", def = "{'requisitionNumber': 1}", unique = true),
        @CompoundIndex(name = "pr_status_priority_idx", def = "{'status': 1, 'priority': 1}"),
        @CompoundIndex(name = "pr_requested_by_idx", def = "{'requestedByUserId': 1, 'createdAt': -1}")
})
public class PurchaseRequisition {

    @Id
    private String id;

    private String requisitionNumber;

    private String requestedByUserId;

    private String requestedByUserName;

    private String department;

    @Builder.Default
    private RequisitionStatus status = RequisitionStatus.DRAFT;

    @Builder.Default
    private RequisitionPriority priority = RequisitionPriority.ROUTINE;

    @Builder.Default
    private List<RequisitionItem> items = new ArrayList<>();

    @Builder.Default
    private BigDecimal totalEstimatedCost = BigDecimal.ZERO;

    private String justification;

    private String approvedByUserId;

    private Instant approvedAt;

    private String rejectionReason;

    private Instant rejectedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}

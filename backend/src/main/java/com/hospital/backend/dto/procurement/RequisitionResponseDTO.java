package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.RequisitionPriority;
import com.hospital.backend.enums.RequisitionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequisitionResponseDTO {

    private String id;
    private String requisitionNumber;
    private String requestedByUserId;
    private String requestedByUserName;
    private String department;
    private RequisitionStatus status;
    private RequisitionPriority priority;
    private List<RequisitionItemDTO> items;
    private BigDecimal totalEstimatedCost;
    private String justification;
    private String approvedByUserId;
    private Instant approvedAt;
    private String rejectionReason;
    private Instant rejectedAt;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
}

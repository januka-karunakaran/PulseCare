package com.hospital.backend.dto.procurement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DisposalRecordResponseDTO {

    private String id;
    private String disposalNumber;
    private String medicineId;
    private String medicineCode;
    private String medicineName;
    private String batchId;
    private String batchNumber;
    private Double disposedQuantity;
    private BigDecimal unitCost;
    private BigDecimal totalDisposedCost;
    private String reason;
    private String disposalMethod;
    private String authorizedByUserId;
    private String witnessName;
    private String certificateReference;
    private Instant disposedAt;
    private Instant createdAt;
}

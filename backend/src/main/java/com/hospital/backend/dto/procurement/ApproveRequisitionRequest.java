package com.hospital.backend.dto.procurement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApproveRequisitionRequest {

    // Map of medicineId -> approvedQuantity (optional; if empty/null, approves all requested quantities)
    private Map<String, Double> approvedQuantities;

    private String notes;
}

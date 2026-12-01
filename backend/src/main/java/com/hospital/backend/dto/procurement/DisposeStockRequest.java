package com.hospital.backend.dto.procurement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DisposeStockRequest {

    @NotBlank(message = "Batch ID is required")
    private String batchId;

    @NotNull(message = "Disposal quantity is required")
    @DecimalMin(value = "0.01", message = "Disposal quantity must be greater than zero")
    private Double quantity;

    @NotBlank(message = "Disposal reason is required")
    private String reason;

    @NotBlank(message = "Disposal method is required")
    private String disposalMethod;

    private String witnessName;

    private String certificateReference;
}

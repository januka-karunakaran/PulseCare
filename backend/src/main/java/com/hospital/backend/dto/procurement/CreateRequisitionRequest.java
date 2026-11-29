package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.RequisitionPriority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateRequisitionRequest {

    private String department;

    private RequisitionPriority priority;

    @NotEmpty(message = "Requisition must contain at least one item")
    @Valid
    private List<RequisitionItemDTO> items;

    private String justification;
}

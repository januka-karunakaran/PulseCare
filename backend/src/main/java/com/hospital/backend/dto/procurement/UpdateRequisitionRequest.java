package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.RequisitionPriority;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateRequisitionRequest {

    private String department;

    private RequisitionPriority priority;

    @Valid
    private List<RequisitionItemDTO> items;

    private String justification;
}

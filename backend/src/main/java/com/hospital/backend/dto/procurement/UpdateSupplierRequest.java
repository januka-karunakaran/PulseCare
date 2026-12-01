package com.hospital.backend.dto.procurement;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSupplierRequest {

    @Size(min = 2, max = 150, message = "Supplier name must be between 2 and 150 characters")
    private String name;

    private String contactPerson;

    private String email;

    private String phone;

    private String address;

    private String taxNumber;

    private List<String> categories;

    private Integer paymentTermsDays;

    private Integer leadTimeDays;

    private String notes;

    private Boolean active;
}

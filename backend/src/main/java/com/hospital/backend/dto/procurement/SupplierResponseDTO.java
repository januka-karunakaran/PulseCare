package com.hospital.backend.dto.procurement;

import com.hospital.backend.enums.SupplierStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierResponseDTO {

    private String id;
    private String supplierCode;
    private String name;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private String taxNumber;
    private SupplierStatus status;
    private List<String> categories;
    private Integer paymentTermsDays;
    private Integer leadTimeDays;
    private String notes;
    private boolean active;
    private String approvedByUserId;
    private Instant approvedAt;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;
}

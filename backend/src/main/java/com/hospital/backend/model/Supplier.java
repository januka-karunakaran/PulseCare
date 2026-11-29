package com.hospital.backend.model;

import com.hospital.backend.enums.SupplierStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "pharmacy_suppliers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "supplier_code_uidx", def = "{'supplierCode': 1}", unique = true),
        @CompoundIndex(name = "supplier_status_name_idx", def = "{'status': 1, 'name': 1}"),
        @CompoundIndex(name = "supplier_active_idx", def = "{'active': 1, 'status': 1}")
})
public class Supplier {

    @Id
    private String id;

    private String supplierCode;

    private String name;

    private String contactPerson;

    private String email;

    private String phone;

    private String address;

    private String taxNumber;

    @Builder.Default
    private SupplierStatus status = SupplierStatus.DRAFT;

    @Builder.Default
    private List<String> categories = new ArrayList<>();

    @Builder.Default
    private Integer paymentTermsDays = 30;

    @Builder.Default
    private Integer leadTimeDays = 7;

    private String notes;

    @Builder.Default
    private boolean active = true;

    private String approvedByUserId;

    private Instant approvedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}

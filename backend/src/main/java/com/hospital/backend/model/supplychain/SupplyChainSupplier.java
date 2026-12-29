package com.hospital.backend.model.supplychain;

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

@Document(collection = "sc_suppliers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "sc_sup_tenant_code_uidx", def = "{'facilityId': 1, 'supplierCode': 1}", unique = true),
        @CompoundIndex(name = "sc_sup_status_idx", def = "{'facilityId': 1, 'status': 1}")
})
public class SupplyChainSupplier {
    @Id
    private String id;
    @Builder.Default
    private String facilityId = "DEFAULT";
    private String supplierCode;
    private String name;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private String registrationNumber;
    @Builder.Default
    private SupplierStatus status = SupplierStatus.APPROVED;
    @Builder.Default
    private List<String> supportedCategories = new ArrayList<>();
    @Builder.Default
    private Integer leadTimeDays = 7;
    @Builder.Default
    private Integer paymentTermsDays = 30;
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Long version;
}

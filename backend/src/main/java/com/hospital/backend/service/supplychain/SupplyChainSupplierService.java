package com.hospital.backend.service.supplychain;

import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.model.supplychain.SupplyChainSupplier;
import com.hospital.backend.repository.supplychain.SupplyChainSupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SupplyChainSupplierService {

    private final SupplyChainSupplierRepository supplierRepository;

    public SupplyChainSupplier createSupplier(String facilityId, SupplyChainSupplier req) {
        String tenant = normalizeFacility(facilityId);
        if (req.getSupplierCode() == null || req.getSupplierCode().isBlank() || req.getName() == null || req.getName().isBlank()) {
            throw new IllegalArgumentException("Supplier code and name are required");
        }
        String code = req.getSupplierCode().trim().toUpperCase(Locale.ROOT);
        if (supplierRepository.findByFacilityIdAndSupplierCode(tenant, code).isPresent()) {
            throw new IllegalStateException("Duplicate supplier code: " + code);
        }
        Instant now = Instant.now();
        return supplierRepository.save(SupplyChainSupplier.builder()
                .facilityId(tenant)
                .supplierCode(code)
                .name(req.getName().trim())
                .contactPerson(req.getContactPerson())
                .email(req.getEmail())
                .phone(req.getPhone())
                .address(req.getAddress())
                .registrationNumber(req.getRegistrationNumber())
                .status(req.getStatus() != null ? req.getStatus() : SupplierStatus.APPROVED)
                .supportedCategories(req.getSupportedCategories() != null ? req.getSupportedCategories() : List.of())
                .leadTimeDays(req.getLeadTimeDays() != null ? req.getLeadTimeDays() : 7)
                .paymentTermsDays(req.getPaymentTermsDays() != null ? req.getPaymentTermsDays() : 30)
                .createdAt(now)
                .updatedAt(now)
                .build());
    }

    public SupplyChainSupplier getSupplier(String facilityId, String id) {
        String tenant = normalizeFacility(facilityId);
        SupplyChainSupplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found: " + id));
        if (!tenant.equals(supplier.getFacilityId())) {
            throw new IllegalStateException("Cross-facility supplier access denied");
        }
        return supplier;
    }

    public SupplyChainSupplier updateStatus(String facilityId, String id, SupplierStatus status) {
        if (status == null) throw new IllegalArgumentException("Supplier status is required");
        SupplyChainSupplier supplier = getSupplier(facilityId, id);
        supplier.setStatus(status);
        supplier.setUpdatedAt(Instant.now());
        return supplierRepository.save(supplier);
    }

    public List<SupplyChainSupplier> listSuppliers(String facilityId, SupplierStatus status) {
        String tenant = normalizeFacility(facilityId);
        return status != null
                ? supplierRepository.findByFacilityIdAndStatusOrderByNameAsc(tenant, status)
                : supplierRepository.findByFacilityIdOrderByNameAsc(tenant);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

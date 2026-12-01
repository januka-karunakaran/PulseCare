package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.CreateSupplierRequest;
import com.hospital.backend.dto.procurement.SupplierResponseDTO;
import com.hospital.backend.dto.procurement.UpdateSupplierRequest;
import com.hospital.backend.enums.SupplierStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SupplierService {

    SupplierResponseDTO createSupplier(CreateSupplierRequest request);

    SupplierResponseDTO updateSupplier(String id, UpdateSupplierRequest request);

    SupplierResponseDTO submitForApproval(String id);

    SupplierResponseDTO approveSupplier(String id);

    SupplierResponseDTO suspendSupplier(String id, String reason);

    SupplierResponseDTO archiveSupplier(String id);

    SupplierResponseDTO getSupplierById(String id);

    SupplierResponseDTO getSupplierByCode(String supplierCode);

    Page<SupplierResponseDTO> listSuppliers(SupplierStatus status, String search, Pageable pageable);
}

package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.CreateSupplierReturnRequest;
import com.hospital.backend.dto.procurement.SupplierReturnResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SupplierReturnService {

    SupplierReturnResponseDTO createSupplierReturn(CreateSupplierReturnRequest request);

    SupplierReturnResponseDTO dispatchSupplierReturn(String id);

    SupplierReturnResponseDTO completeSupplierReturn(String id, String creditNoteReference);

    SupplierReturnResponseDTO getSupplierReturnById(String id);

    Page<SupplierReturnResponseDTO> listSupplierReturns(String supplierId, Pageable pageable);
}

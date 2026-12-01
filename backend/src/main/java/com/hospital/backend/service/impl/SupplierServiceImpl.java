package com.hospital.backend.service.impl;

import com.hospital.backend.dto.procurement.CreateSupplierRequest;
import com.hospital.backend.dto.procurement.SupplierResponseDTO;
import com.hospital.backend.dto.procurement.UpdateSupplierRequest;
import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.DuplicateResourceException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.Supplier;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.SupplierRepository;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.SupplierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final AuthorizationService authz;
    private final ClinicalAuditService auditService;

    @Override
    public SupplierResponseDTO createSupplier(CreateSupplierRequest request) {
        if (!authz.canManageSuppliers()) {
            throw new AccessDeniedException("Only Administrators and Pharmacists can create suppliers");
        }

        String code = request.getSupplierCode().trim().toUpperCase();
        if (supplierRepository.existsBySupplierCode(code)) {
            throw new DuplicateResourceException("Supplier with code " + code + " already exists");
        }

        Instant now = Instant.now();
        Supplier supplier = Supplier.builder()
                .supplierCode(code)
                .name(request.getName().trim())
                .contactPerson(request.getContactPerson() != null ? request.getContactPerson().trim() : null)
                .email(request.getEmail() != null ? request.getEmail().trim().toLowerCase() : null)
                .phone(request.getPhone() != null ? request.getPhone().trim() : null)
                .address(request.getAddress() != null ? request.getAddress().trim() : null)
                .taxNumber(request.getTaxNumber() != null ? request.getTaxNumber().trim().toUpperCase() : null)
                .status(SupplierStatus.DRAFT)
                .categories(request.getCategories() != null ? request.getCategories() : new ArrayList<>())
                .paymentTermsDays(request.getPaymentTermsDays() != null ? request.getPaymentTermsDays() : 30)
                .leadTimeDays(request.getLeadTimeDays() != null ? request.getLeadTimeDays() : 7)
                .notes(request.getNotes() != null ? request.getNotes().trim() : null)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Supplier saved = supplierRepository.save(supplier);
        auditService.audit(null, "Supplier", saved.getId(),
                ClinicalAuditAction.SUPPLIER_CREATED, "SUCCESS", null,
                "Created draft supplier: " + saved.getSupplierCode() + " - " + saved.getName());
        log.info("Created supplier {} ({})", saved.getSupplierCode(), saved.getName());
        return mapToDTO(saved);
    }

    @Override
    public SupplierResponseDTO updateSupplier(String id, UpdateSupplierRequest request) {
        if (!authz.canManageSuppliers()) {
            throw new AccessDeniedException("Only Administrators and Pharmacists can update suppliers");
        }

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));

        if (supplier.getStatus() == SupplierStatus.ARCHIVED) {
            throw new BadRequestException("Cannot update an archived supplier");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            supplier.setName(request.getName().trim());
        }
        if (request.getContactPerson() != null) {
            supplier.setContactPerson(request.getContactPerson().trim());
        }
        if (request.getEmail() != null) {
            supplier.setEmail(request.getEmail().trim().toLowerCase());
        }
        if (request.getPhone() != null) {
            supplier.setPhone(request.getPhone().trim());
        }
        if (request.getAddress() != null) {
            supplier.setAddress(request.getAddress().trim());
        }
        if (request.getTaxNumber() != null) {
            supplier.setTaxNumber(request.getTaxNumber().trim().toUpperCase());
        }
        if (request.getCategories() != null) {
            supplier.setCategories(request.getCategories());
        }
        if (request.getPaymentTermsDays() != null) {
            supplier.setPaymentTermsDays(request.getPaymentTermsDays());
        }
        if (request.getLeadTimeDays() != null) {
            supplier.setLeadTimeDays(request.getLeadTimeDays());
        }
        if (request.getNotes() != null) {
            supplier.setNotes(request.getNotes().trim());
        }
        if (request.getActive() != null) {
            supplier.setActive(request.getActive());
        }

        supplier.setUpdatedAt(Instant.now());
        Supplier updated = supplierRepository.save(supplier);
        auditService.audit(null, "Supplier", updated.getId(),
                ClinicalAuditAction.SUPPLIER_UPDATED, "SUCCESS", null,
                "Updated supplier: " + updated.getSupplierCode());
        return mapToDTO(updated);
    }

    @Override
    public SupplierResponseDTO submitForApproval(String id) {
        if (!authz.canManageSuppliers()) {
            throw new AccessDeniedException("Not authorized to submit suppliers for approval");
        }

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));

        if (supplier.getStatus() != SupplierStatus.DRAFT) {
            throw new BadRequestException("Only DRAFT suppliers can be submitted for approval. Current: " + supplier.getStatus());
        }

        supplier.setStatus(SupplierStatus.PENDING_APPROVAL);
        supplier.setUpdatedAt(Instant.now());
        Supplier saved = supplierRepository.save(supplier);

        auditService.audit(null, "Supplier", saved.getId(),
                ClinicalAuditAction.SUPPLIER_SUBMITTED, "SUCCESS", null,
                "Submitted supplier " + saved.getSupplierCode() + " for approval");
        return mapToDTO(saved);
    }

    @Override
    public SupplierResponseDTO approveSupplier(String id) {
        if (!authz.canApproveSuppliers()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can approve suppliers");
        }

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));

        if (supplier.getStatus() != SupplierStatus.PENDING_APPROVAL && supplier.getStatus() != SupplierStatus.SUSPENDED) {
            throw new BadRequestException("Only PENDING_APPROVAL or SUSPENDED suppliers can be approved. Current: " + supplier.getStatus());
        }

        User approver = authz.getCurrentUser();
        supplier.setStatus(SupplierStatus.APPROVED);
        supplier.setActive(true);
        supplier.setApprovedByUserId(approver != null ? approver.getId() : "SYSTEM");
        supplier.setApprovedAt(Instant.now());
        supplier.setUpdatedAt(Instant.now());

        Supplier saved = supplierRepository.save(supplier);
        auditService.audit(null, "Supplier", saved.getId(),
                ClinicalAuditAction.SUPPLIER_APPROVED, "SUCCESS", null,
                "Approved supplier " + saved.getSupplierCode());
        log.info("Supplier {} approved by {}", saved.getSupplierCode(), supplier.getApprovedByUserId());
        return mapToDTO(saved);
    }

    @Override
    public SupplierResponseDTO suspendSupplier(String id, String reason) {
        if (!authz.canApproveSuppliers()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can suspend suppliers");
        }

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));

        if (supplier.getStatus() != SupplierStatus.APPROVED) {
            throw new BadRequestException("Only APPROVED suppliers can be suspended. Current: " + supplier.getStatus());
        }

        supplier.setStatus(SupplierStatus.SUSPENDED);
        supplier.setUpdatedAt(Instant.now());
        Supplier saved = supplierRepository.save(supplier);

        auditService.audit(null, "Supplier", saved.getId(),
                ClinicalAuditAction.SUPPLIER_SUSPENDED, "SUCCESS", null,
                "Suspended supplier " + saved.getSupplierCode() + ". Reason: " + (reason != null ? reason : "None provided"));
        log.warn("Supplier {} suspended. Reason: {}", saved.getSupplierCode(), reason);
        return mapToDTO(saved);
    }

    @Override
    public SupplierResponseDTO archiveSupplier(String id) {
        if (!authz.canApproveSuppliers()) {
            throw new AccessDeniedException("Segregation of duties: Only Administrators can archive suppliers");
        }

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));

        if (supplier.getStatus() == SupplierStatus.ARCHIVED) {
            throw new BadRequestException("Supplier is already archived");
        }

        supplier.setStatus(SupplierStatus.ARCHIVED);
        supplier.setActive(false);
        supplier.setUpdatedAt(Instant.now());
        Supplier saved = supplierRepository.save(supplier);

        auditService.audit(null, "Supplier", saved.getId(),
                ClinicalAuditAction.SUPPLIER_ARCHIVED, "SUCCESS", null,
                "Archived supplier " + saved.getSupplierCode());
        return mapToDTO(saved);
    }

    @Override
    public SupplierResponseDTO getSupplierById(String id) {
        if (!authz.canViewSuppliers()) {
            throw new AccessDeniedException("Not authorized to view supplier master data");
        }

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + id));
        return mapToDTO(supplier);
    }

    @Override
    public SupplierResponseDTO getSupplierByCode(String supplierCode) {
        if (!authz.canViewSuppliers()) {
            throw new AccessDeniedException("Not authorized to view supplier master data");
        }

        Supplier supplier = supplierRepository.findBySupplierCode(supplierCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with code: " + supplierCode));
        return mapToDTO(supplier);
    }

    @Override
    public Page<SupplierResponseDTO> listSuppliers(SupplierStatus status, String search, Pageable pageable) {
        if (!authz.canViewSuppliers()) {
            throw new AccessDeniedException("Not authorized to view supplier master data");
        }

        if (search != null && !search.isBlank()) {
            return supplierRepository.searchSuppliers(status, search.trim(), pageable).map(this::mapToDTO);
        } else if (status != null) {
            return supplierRepository.findByStatus(status, pageable).map(this::mapToDTO);
        } else {
            return supplierRepository.findAll(pageable).map(this::mapToDTO);
        }
    }

    private SupplierResponseDTO mapToDTO(Supplier s) {
        return SupplierResponseDTO.builder()
                .id(s.getId())
                .supplierCode(s.getSupplierCode())
                .name(s.getName())
                .contactPerson(s.getContactPerson())
                .email(s.getEmail())
                .phone(s.getPhone())
                .address(s.getAddress())
                .taxNumber(s.getTaxNumber())
                .status(s.getStatus())
                .categories(s.getCategories())
                .paymentTermsDays(s.getPaymentTermsDays())
                .leadTimeDays(s.getLeadTimeDays())
                .notes(s.getNotes())
                .active(s.isActive())
                .approvedByUserId(s.getApprovedByUserId())
                .approvedAt(s.getApprovedAt())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .version(s.getVersion())
                .build();
    }
}

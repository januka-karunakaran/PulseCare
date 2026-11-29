package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.RequisitionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PurchaseRequisitionService {

    RequisitionResponseDTO createRequisition(CreateRequisitionRequest request);

    RequisitionResponseDTO updateRequisition(String id, UpdateRequisitionRequest request);

    RequisitionResponseDTO submitRequisition(String id);

    RequisitionResponseDTO approveRequisition(String id, ApproveRequisitionRequest request);

    RequisitionResponseDTO rejectRequisition(String id, RejectRequisitionRequest request);

    RequisitionResponseDTO cancelRequisition(String id);

    RequisitionResponseDTO getRequisitionById(String id);

    Page<RequisitionResponseDTO> listRequisitions(RequisitionStatus status, Pageable pageable);

    List<ReorderRecommendationDTO> getReorderRecommendations();
}

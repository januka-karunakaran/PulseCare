package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.*;
import com.hospital.backend.enums.PurchaseOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PurchaseOrderService {

    PurchaseOrderResponseDTO createPurchaseOrder(CreatePurchaseOrderRequest request);

    PurchaseOrderResponseDTO createPurchaseOrderFromRequisition(String requisitionId, String supplierId);

    PurchaseOrderResponseDTO updatePurchaseOrder(String id, UpdatePurchaseOrderRequest request);

    PurchaseOrderResponseDTO submitPurchaseOrder(String id);

    PurchaseOrderResponseDTO approvePurchaseOrder(String id);

    PurchaseOrderResponseDTO rejectPurchaseOrder(String id, String reason);

    PurchaseOrderResponseDTO amendPurchaseOrder(String id, AmendPurchaseOrderRequest request);

    PurchaseOrderResponseDTO cancelPurchaseOrder(String id, String reason);

    PurchaseOrderResponseDTO getPurchaseOrderById(String id);

    PurchaseOrderResponseDTO getPurchaseOrderByNumber(String poNumber);

    Page<PurchaseOrderResponseDTO> listPurchaseOrders(PurchaseOrderStatus status, String supplierId, String search, Pageable pageable);
}

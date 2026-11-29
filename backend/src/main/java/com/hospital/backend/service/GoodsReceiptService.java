package com.hospital.backend.service;

import com.hospital.backend.dto.procurement.GoodsReceiptResponseDTO;
import com.hospital.backend.dto.procurement.ReceiveGoodsRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GoodsReceiptService {

    GoodsReceiptResponseDTO receiveGoods(ReceiveGoodsRequest request);

    GoodsReceiptResponseDTO getGoodsReceiptById(String id);

    GoodsReceiptResponseDTO getGoodsReceiptByNumber(String grnNumber);

    Page<GoodsReceiptResponseDTO> listGoodsReceipts(String purchaseOrderId, Pageable pageable);
}

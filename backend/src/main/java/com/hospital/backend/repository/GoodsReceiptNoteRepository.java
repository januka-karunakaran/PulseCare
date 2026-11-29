package com.hospital.backend.repository;

import com.hospital.backend.model.GoodsReceiptNote;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GoodsReceiptNoteRepository extends MongoRepository<GoodsReceiptNote, String> {

    Optional<GoodsReceiptNote> findByGrnNumber(String grnNumber);

    Optional<GoodsReceiptNote> findByIdempotencyKey(String idempotencyKey);

    Page<GoodsReceiptNote> findByPurchaseOrderId(String purchaseOrderId, Pageable pageable);

    long count();
}

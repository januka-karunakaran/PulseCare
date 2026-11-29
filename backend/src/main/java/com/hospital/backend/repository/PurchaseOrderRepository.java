package com.hospital.backend.repository;

import com.hospital.backend.enums.PurchaseOrderStatus;
import com.hospital.backend.model.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends MongoRepository<PurchaseOrder, String> {

    Optional<PurchaseOrder> findByPoNumber(String poNumber);

    Page<PurchaseOrder> findByStatus(PurchaseOrderStatus status, Pageable pageable);

    Page<PurchaseOrder> findBySupplierId(String supplierId, Pageable pageable);

    @Query("{ $and: [ " +
            "  { $or: [ { 'status': ?0 }, { ?0: null } ] }, " +
            "  { $or: [ { 'supplierId': ?1 }, { ?1: null } ] }, " +
            "  { $or: [ " +
            "    { 'poNumber': { $regex: ?2, $options: 'i' } }, " +
            "    { 'supplierName': { $regex: ?2, $options: 'i' } } " +
            "  ] } " +
            "] }")
    Page<PurchaseOrder> searchPurchaseOrders(PurchaseOrderStatus status, String supplierId, String searchRegex, Pageable pageable);

    long count();
}

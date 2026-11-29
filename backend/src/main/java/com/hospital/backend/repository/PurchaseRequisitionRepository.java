package com.hospital.backend.repository;

import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.model.PurchaseRequisition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseRequisitionRepository extends MongoRepository<PurchaseRequisition, String> {

    Optional<PurchaseRequisition> findByRequisitionNumber(String requisitionNumber);

    Page<PurchaseRequisition> findByStatus(RequisitionStatus status, Pageable pageable);

    Page<PurchaseRequisition> findByRequestedByUserId(String requestedByUserId, Pageable pageable);

    long count();
}

package com.hospital.backend.repository;

import com.hospital.backend.model.SupplierReturn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierReturnRepository extends MongoRepository<SupplierReturn, String> {

    Optional<SupplierReturn> findByReturnNumber(String returnNumber);

    Page<SupplierReturn> findBySupplierId(String supplierId, Pageable pageable);

    long countBySupplierId(String supplierId);

    long count();
}

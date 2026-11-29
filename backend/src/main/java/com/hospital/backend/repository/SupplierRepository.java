package com.hospital.backend.repository;

import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.model.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierRepository extends MongoRepository<Supplier, String> {

    Optional<Supplier> findBySupplierCode(String supplierCode);

    boolean existsBySupplierCode(String supplierCode);

    Page<Supplier> findByStatus(SupplierStatus status, Pageable pageable);

    @Query("{ $and: [ " +
            "  { $or: [ { 'status': ?0 }, { ?0: null } ] }, " +
            "  { $or: [ " +
            "    { 'name': { $regex: ?1, $options: 'i' } }, " +
            "    { 'supplierCode': { $regex: ?1, $options: 'i' } } " +
            "  ] } " +
            "] }")
    Page<Supplier> searchSuppliers(SupplierStatus status, String searchRegex, Pageable pageable);
}

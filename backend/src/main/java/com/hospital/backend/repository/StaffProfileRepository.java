package com.hospital.backend.repository;

import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.StaffProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffProfileRepository extends MongoRepository<StaffProfile, String> {
    Optional<StaffProfile> findByUserId(String userId);
    Optional<StaffProfile> findByEmployeeCode(String employeeCode);
    Page<StaffProfile> findByDepartment(String department, Pageable pageable);
    List<StaffProfile> findByDepartmentAndRoleAndActive(String department, StaffRole role, Boolean active);
    Page<StaffProfile> findByActive(Boolean active, Pageable pageable);
}

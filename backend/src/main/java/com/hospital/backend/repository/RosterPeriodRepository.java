package com.hospital.backend.repository;

import com.hospital.backend.enums.RosterPeriodStatus;
import com.hospital.backend.model.RosterPeriod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RosterPeriodRepository extends MongoRepository<RosterPeriod, String> {
    Page<RosterPeriod> findByDepartment(String department, Pageable pageable);
    Optional<RosterPeriod> findByDepartmentAndStatus(String department, RosterPeriodStatus status);
}

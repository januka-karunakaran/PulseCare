package com.hospital.backend.repository;

import com.hospital.backend.enums.ShiftSwapStatus;
import com.hospital.backend.model.ShiftSwapRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShiftSwapRequestRepository extends MongoRepository<ShiftSwapRequest, String> {
    Page<ShiftSwapRequest> findByRequestorUserId(String requestorUserId, Pageable pageable);
    Page<ShiftSwapRequest> findByTargetUserId(String targetUserId, Pageable pageable);
    Page<ShiftSwapRequest> findByRosterPeriodIdAndStatus(String rosterPeriodId, ShiftSwapStatus status, Pageable pageable);
    List<ShiftSwapRequest> findByTargetUserIdAndStatus(String targetUserId, ShiftSwapStatus status);
}

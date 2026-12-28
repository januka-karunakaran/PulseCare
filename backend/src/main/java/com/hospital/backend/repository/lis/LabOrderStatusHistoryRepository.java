package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.LabOrderStatusHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LabOrderStatusHistoryRepository extends MongoRepository<LabOrderStatusHistory, String> {
    List<LabOrderStatusHistory> findByLabOrderIdOrderByChangedAtDesc(String labOrderId);
}

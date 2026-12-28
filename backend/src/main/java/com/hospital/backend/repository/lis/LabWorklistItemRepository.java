package com.hospital.backend.repository.lis;

import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.enums.lis.LisProcessingStage;
import com.hospital.backend.model.lis.LabWorklistItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LabWorklistItemRepository extends MongoRepository<LabWorklistItem, String> {
    Page<LabWorklistItem> findByDepartment(LisDepartment department, Pageable pageable);
    Page<LabWorklistItem> findByDepartmentAndStage(LisDepartment department, LisProcessingStage stage, Pageable pageable);
    Page<LabWorklistItem> findByAssignedToUserId(String userId, Pageable pageable);
}

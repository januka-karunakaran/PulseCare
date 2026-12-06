package com.hospital.backend.service;

import com.hospital.backend.dto.coordination.CreateClinicalTaskRequest;
import com.hospital.backend.enums.ClinicalTaskStatus;
import com.hospital.backend.enums.StaffRole;
import com.hospital.backend.model.ClinicalTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ClinicalTaskService {

    ClinicalTask createTask(String createdByUserId, CreateClinicalTaskRequest request);

    ClinicalTask claimTask(String taskId, String userId);

    ClinicalTask completeTask(String taskId, String userId, String notes);

    Page<ClinicalTask> getRoleQueue(StaffRole role, ClinicalTaskStatus status, Pageable pageable);

    Page<ClinicalTask> getMyTasks(String userId, ClinicalTaskStatus status, Pageable pageable);

    List<ClinicalTask> getPatientTasks(String patientId);
}

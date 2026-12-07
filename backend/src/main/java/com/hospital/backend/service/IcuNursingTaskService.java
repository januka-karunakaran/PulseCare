package com.hospital.backend.service;

import com.hospital.backend.model.IcuNursingTask;

public interface IcuNursingTaskService {
    IcuNursingTask createTask(String encounterId, String title, String assignedNurseId);
    IcuNursingTask completeTask(String taskId, String actorId);
}

package com.hospital.backend.repository.lis;

import com.hospital.backend.model.lis.LabSpecimenEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LabSpecimenEventRepository extends MongoRepository<LabSpecimenEvent, String> {
    List<LabSpecimenEvent> findBySpecimenIdOrderByOccurredAtDesc(String specimenId);
}

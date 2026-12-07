package com.hospital.backend.repository;

import com.hospital.backend.model.IcuCareTeamAssignment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface IcuCareTeamRepository extends MongoRepository<IcuCareTeamAssignment, String> {
    List<IcuCareTeamAssignment> findByEncounterIdAndActiveTrue(String encounterId);
}

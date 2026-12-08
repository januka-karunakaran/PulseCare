package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.TransportCrewMember;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TransportCrewRepository extends MongoRepository<TransportCrewMember, String> {
    Optional<TransportCrewMember> findByStaffId(String staffId);
}

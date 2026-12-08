package com.hospital.backend.repository.transport;

import com.hospital.backend.model.transport.InterfacilityTransfer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InterfacilityTransferRepository extends MongoRepository<InterfacilityTransfer, String> {
    Optional<InterfacilityTransfer> findByTransferId(String transferId);
}

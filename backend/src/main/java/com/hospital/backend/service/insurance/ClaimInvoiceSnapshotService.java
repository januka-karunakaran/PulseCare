package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimInvoiceSnapshot;
import com.hospital.backend.repository.insurance.ClaimInvoiceSnapshotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimInvoiceSnapshotService {
    private final ClaimInvoiceSnapshotRepository repository;

    public ClaimInvoiceSnapshot capture(ClaimInvoiceSnapshot snapshot) {
        snapshot.setSnapshotHash(Integer.toHexString((snapshot.getInvoiceId() + ":" + snapshot.getTotalAmount()).hashCode()));
        return repository.save(snapshot);
    }
}

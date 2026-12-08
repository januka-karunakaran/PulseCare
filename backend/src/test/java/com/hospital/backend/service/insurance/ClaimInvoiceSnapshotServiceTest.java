package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimInvoiceSnapshot;
import com.hospital.backend.repository.insurance.ClaimInvoiceSnapshotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaimInvoiceSnapshotServiceTest {
    @Mock
    private ClaimInvoiceSnapshotRepository repository;

    @InjectMocks
    private ClaimInvoiceSnapshotService service;

    @Test
    void capturesImmutableSnapshotHash() {
        ClaimInvoiceSnapshot s = new ClaimInvoiceSnapshot();
        s.setInvoiceId("INV-1");
        s.setTotalAmount(new BigDecimal("500.00"));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertNotNull(service.capture(s).getSnapshotHash());
    }
}

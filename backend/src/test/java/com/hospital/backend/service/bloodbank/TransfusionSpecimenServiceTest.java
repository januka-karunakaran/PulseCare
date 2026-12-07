package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionSpecimenCustody;
import com.hospital.backend.repository.bloodbank.TransfusionSpecimenCustodyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class TransfusionSpecimenServiceTest {
    @Mock
    private TransfusionSpecimenCustodyRepository specimenRepository;

    @InjectMocks
    private TransfusionSpecimenService service;

    @Test
    void blocksSpecimenWithoutBedsideIdentityVerification() {
        TransfusionSpecimenCustody spec = new TransfusionSpecimenCustody();
        spec.setSpecimenId("SPEC-1");
        spec.setBedsideIdentityVerified(false);
        assertThrows(IllegalStateException.class, () -> service.recordSpecimen(spec));
    }
}

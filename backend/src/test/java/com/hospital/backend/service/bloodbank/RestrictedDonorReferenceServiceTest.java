package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.RestrictedDonorReference;
import com.hospital.backend.repository.bloodbank.RestrictedDonorReferenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestrictedDonorReferenceServiceTest {
    @Mock
    private RestrictedDonorReferenceRepository donorRepository;

    @InjectMocks
    private RestrictedDonorReferenceService service;

    @Test
    void forcesUnverifiedEligibilityOnRegister() {
        RestrictedDonorReference ref = new RestrictedDonorReference();
        ref.setDonorToken("DON-TOK-1");
        ref.setEligibilityStatus("ELIGIBLE");
        when(donorRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        RestrictedDonorReference saved = service.registerReference(ref);
        assertEquals("UNVERIFIED", saved.getEligibilityStatus());
    }
}

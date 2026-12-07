package com.hospital.backend.service;

import com.hospital.backend.repository.IcuReferralRepository;
import com.hospital.backend.service.impl.IcuReferralServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IcuReferralServiceTest {

    @Mock
    private IcuReferralRepository repository;

    @InjectMocks
    private IcuReferralServiceImpl service;

    @Test
    void createReferral_requiresEncounterId() {
        assertThrows(IllegalArgumentException.class, () ->
                service.createReferral("p1", "", "ED", "Sepsis", "k1", "doc1"));
    }
}

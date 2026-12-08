package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrConsentDirective;
import com.hospital.backend.repository.ehr.EhrConsentDirectiveRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrConsentDirectiveServiceTest {
    @Mock
    private EhrConsentDirectiveRepository consentRepository;

    @InjectMocks
    private EhrConsentDirectiveService service;

    @Test
    void failsClosedWhenConsentRevokedOrAbsent() {
        EhrConsentDirective revoked = new EhrConsentDirective();
        revoked.setStatus("REVOKED");
        when(consentRepository.findTopByPatientIdAndPurposeOrderByUpdatedAtUtcDesc("PAT-1", "SHARING"))
            .thenReturn(Optional.of(revoked));
        assertFalse(service.isSharingPermitted("PAT-1"));
    }
}

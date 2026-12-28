package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.interop.Hl7MessageRecord;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.interop.Hl7MessageRecordRepository;
import com.hospital.backend.service.ehr.EhrConsentDirectiveService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Hl7OutboundGenerationServiceTest {

    @Mock private LabResultRepository resultRepository;
    @Mock private Hl7MessageRecordRepository messageRepository;
    @Mock private EhrConsentDirectiveService consentService;

    private Hl7OutboundGenerationService service;

    @BeforeEach
    void setUp() {
        service = new Hl7OutboundGenerationService(
                resultRepository, new Hl7MessageParserService(), messageRepository, consentService);
    }

    @Test
    void generateOruR01_blocksUnreleasedResult() {
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(
                LabResult.builder().id("res-1").workflowStatus(LabResultWorkflowStatus.ENTERED).build()));
        assertThrows(BadRequestException.class, () -> service.generateOruR01("res-1", "HOSP-B"));
    }

    @Test
    void generateOruR01_generatesValidatedMessageWhenReleasedAndConsented() {
        when(resultRepository.findById("res-1")).thenReturn(Optional.of(
                LabResult.builder().id("res-1").patientId("pat-1").labOrderId("ord-1")
                        .testCode("HGB").resultType("NUMERIC").resultValue("14.0").unit("g/dL")
                        .workflowStatus(LabResultWorkflowStatus.RELEASED).build()));
        when(consentService.isSharingPermitted("pat-1")).thenReturn(true);
        when(messageRepository.save(any(Hl7MessageRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        Hl7MessageRecord rec = service.generateOruR01("res-1", "HOSP-B");
        assertEquals(IntegrationTransactionStatus.VALIDATED, rec.getStatus());
        assertTrue(rec.getRawPayload().contains("ORU^R01"));
    }
}

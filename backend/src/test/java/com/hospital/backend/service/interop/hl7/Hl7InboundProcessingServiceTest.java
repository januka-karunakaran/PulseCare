package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.enums.interop.IntegrationTransactionStatus;
import com.hospital.backend.model.interop.Hl7MessageRecord;
import com.hospital.backend.repository.interop.Hl7MessageRecordRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.interop.IntegrationTransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Hl7InboundProcessingServiceTest {

    @Mock private Hl7MessageRecordRepository messageRepository;
    @Mock private IntegrationTransactionService transactionService;
    @Mock private ClinicalAuditService auditService;

    private Hl7InboundProcessingService service;

    @BeforeEach
    void setUp() {
        service = new Hl7InboundProcessingService(
                new Hl7MessageParserService(), messageRepository, transactionService, auditService);
    }

    @Test
    void processInbound_rejectsMalformedMessage() {
        when(messageRepository.save(any(Hl7MessageRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        Hl7MessageRecord rec = service.processInbound("ORG-1", "BAD_PAYLOAD");
        assertEquals(IntegrationTransactionStatus.REJECTED, rec.getStatus());
    }

    @Test
    void processInbound_ignoresDuplicateControlId() {
        String hl7 = "MSH|^~\\&|EXT|ORG|PULSECARE|MAIN|20261228||ORU^R01|CTRL-1|P|2.5.1\nPID|1||PAT-1";
        when(messageRepository.findBySourceOrganizationIdAndMessageControlId("ORG-1", "CTRL-1"))
                .thenReturn(Optional.of(Hl7MessageRecord.builder().id("m-1").build()));
        Hl7MessageRecord rec = service.processInbound("ORG-1", hl7);
        assertEquals(IntegrationTransactionStatus.DUPLICATE_IGNORED, rec.getStatus());
    }
}

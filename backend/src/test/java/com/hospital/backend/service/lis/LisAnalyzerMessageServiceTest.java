package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.AnalyzerResultMessageRequest;
import com.hospital.backend.enums.LabResultWorkflowStatus;
import com.hospital.backend.enums.SpecimenStatus;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.model.lis.AnalyzerMessageRecord;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import com.hospital.backend.repository.lis.AnalyzerMessageRecordRepository;
import com.hospital.backend.service.ClinicalAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LisAnalyzerMessageServiceTest {

    @Mock
    private AnalyzerMessageRecordRepository messageRepository;
    @Mock
    private LabSpecimenRepository specimenRepository;
    @Mock
    private LabResultRepository resultRepository;
    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private LisAnalyzerMessageService service;

    @Test
    void processMessage_ignoresDuplicateControlId() {
        when(messageRepository.findByMessageControlId("MSG-1")).thenReturn(Optional.of(
                AnalyzerMessageRecord.builder().id("m-1").messageControlId("MSG-1").createdResultId("res-1").build()));

        AnalyzerMessageRecord res = service.processMessage(AnalyzerResultMessageRequest.builder()
                .messageControlId("MSG-1").instrumentId("INST-1").specimenBarcode("BC-1").testCode("HGB").numericValue(14.0).build());
        assertEquals("DUPLICATE_IGNORED", res.getProcessingState());
        verify(resultRepository, never()).save(any());
    }

    @Test
    void processMessage_rejectsPatientMismatch() {
        when(messageRepository.findByMessageControlId("MSG-2")).thenReturn(Optional.empty());
        when(specimenRepository.findByBarcodeValue("BC-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").patientId("pat-1").collectionStatus(SpecimenStatus.ACCESSIONED).build()));
        when(messageRepository.save(any(AnalyzerMessageRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        AnalyzerMessageRecord res = service.processMessage(AnalyzerResultMessageRequest.builder()
                .messageControlId("MSG-2").instrumentId("INST-1").specimenBarcode("BC-1")
                .expectedPatientId("pat-wrong").testCode("HGB").numericValue(14.0).build());
        assertEquals("REJECTED", res.getProcessingState());
        verify(resultRepository, never()).save(any());
    }

    @Test
    void processMessage_importsAsUnverifiedEnteredResult() {
        when(messageRepository.findByMessageControlId("MSG-3")).thenReturn(Optional.empty());
        when(specimenRepository.findByBarcodeValue("BC-1")).thenReturn(Optional.of(
                LabSpecimen.builder().id("spc-1").labOrderId("ord-1").patientId("pat-1")
                        .collectionStatus(SpecimenStatus.ACCESSIONED).build()));
        when(resultRepository.save(any(LabResult.class))).thenAnswer(inv -> {
            LabResult r = inv.getArgument(0);
            r.setId("res-3");
            assertEquals(LabResultWorkflowStatus.ENTERED, r.getWorkflowStatus());
            return r;
        });
        when(messageRepository.save(any(AnalyzerMessageRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        AnalyzerMessageRecord res = service.processMessage(AnalyzerResultMessageRequest.builder()
                .messageControlId("MSG-3").instrumentId("INST-1").specimenBarcode("BC-1")
                .expectedPatientId("pat-1").testCode("HGB").numericValue(14.2).unit("g/dL").build());
        assertEquals("PROCESSED", res.getProcessingState());
        assertEquals("res-3", res.getCreatedResultId());
    }
}

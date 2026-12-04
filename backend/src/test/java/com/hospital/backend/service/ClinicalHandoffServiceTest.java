package com.hospital.backend.service;

import com.hospital.backend.enums.HandoffStatus;
import com.hospital.backend.model.ClinicalHandoff;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.ClinicalHandoffRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.impl.ClinicalHandoffServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClinicalHandoffServiceTest {

    @Mock
    private ClinicalHandoffRepository handoffRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClinicalAuditService auditService;

    @InjectMocks
    private ClinicalHandoffServiceImpl handoffService;

    @Test
    void testCreateAndAcknowledgeHandoff() {
        when(userRepository.findById("doc-1")).thenReturn(Optional.of(User.builder().id("doc-1").fullName("Dr. A").build()));
        when(userRepository.findById("doc-2")).thenReturn(Optional.of(User.builder().id("doc-2").fullName("Dr. B").build()));
        when(handoffRepository.save(any(ClinicalHandoff.class))).thenAnswer(i -> {
            ClinicalHandoff h = i.getArgument(0);
            if (h.getId() == null) h.setId("ho-1");
            return h;
        });

        ClinicalHandoff req = ClinicalHandoff.builder()
                .patientId("pat-1")
                .toUserId("doc-2")
                .situation("Post-op day 1")
                .background("Appendectomy")
                .assessment("Stable")
                .recommendation("Monitor vitals")
                .build();

        ClinicalHandoff created = handoffService.createHandoff("doc-1", req);
        assertThat(created.getStatus()).isEqualTo(HandoffStatus.SUBMITTED);
        assertThat(created.getFromUserName()).isEqualTo("Dr. A");

        when(handoffRepository.findById("ho-1")).thenReturn(Optional.of(created));
        ClinicalHandoff ack = handoffService.acknowledgeHandoff("ho-1", "doc-2", "Received and reviewed");
        assertThat(ack.getStatus()).isEqualTo(HandoffStatus.ACKNOWLEDGED);
        assertThat(ack.getAcknowledgmentNotes()).isEqualTo("Received and reviewed");
    }
}

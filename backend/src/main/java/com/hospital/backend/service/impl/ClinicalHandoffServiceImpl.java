package com.hospital.backend.service.impl;

import com.hospital.backend.enums.ClinicalAuditAction;
import com.hospital.backend.enums.HandoffStatus;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.ClinicalHandoff;
import com.hospital.backend.model.User;
import com.hospital.backend.repository.ClinicalHandoffRepository;
import com.hospital.backend.repository.UserRepository;
import com.hospital.backend.service.ClinicalAuditService;
import com.hospital.backend.service.ClinicalHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicalHandoffServiceImpl implements ClinicalHandoffService {

    private final ClinicalHandoffRepository handoffRepository;
    private final UserRepository userRepository;
    private final ClinicalAuditService auditService;

    @Override
    @Transactional
    public ClinicalHandoff createHandoff(String fromUserId, ClinicalHandoff handoff) {
        User fromUser = userRepository.findById(fromUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender user not found: " + fromUserId));
        User toUser = userRepository.findById(handoff.getToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient user not found: " + handoff.getToUserId()));

        handoff.setFromUserId(fromUserId);
        handoff.setFromUserName(fromUser.getFullName());
        handoff.setToUserName(toUser.getFullName());
        handoff.setStatus(HandoffStatus.SUBMITTED);
        handoff.setCreatedAt(Instant.now());
        handoff.setUpdatedAt(Instant.now());

        ClinicalHandoff saved = handoffRepository.save(handoff);
        auditService.audit(saved.getPatientId(), "CLINICAL_HANDOFF", saved.getId(),
                ClinicalAuditAction.CLINICAL_HANDOFF_CREATED, "SUCCESS", null,
                "SBAR handoff submitted to " + toUser.getFullName());
        return saved;
    }

    @Override
    @Transactional
    public ClinicalHandoff acknowledgeHandoff(String handoffId, String toUserId, String notes) {
        ClinicalHandoff handoff = handoffRepository.findById(handoffId)
                .orElseThrow(() -> new ResourceNotFoundException("Handoff not found: " + handoffId));

        if (!handoff.getToUserId().equals(toUserId)) {
            throw new IllegalArgumentException("Only the designated recipient can acknowledge this handoff");
        }
        if (handoff.getStatus() == HandoffStatus.ACKNOWLEDGED) {
            throw new IllegalStateException("Handoff is already acknowledged");
        }

        handoff.setStatus(HandoffStatus.ACKNOWLEDGED);
        handoff.setAcknowledgedAt(Instant.now());
        handoff.setAcknowledgmentNotes(notes);
        handoff.setUpdatedAt(Instant.now());

        ClinicalHandoff saved = handoffRepository.save(handoff);
        auditService.audit(saved.getPatientId(), "CLINICAL_HANDOFF", saved.getId(),
                ClinicalAuditAction.CLINICAL_HANDOFF_ACKNOWLEDGED, "SUCCESS", null,
                "SBAR handoff acknowledged by " + handoff.getToUserName());
        return saved;
    }

    @Override
    public Page<ClinicalHandoff> getPendingHandoffsForUser(String toUserId, Pageable pageable) {
        return handoffRepository.findByToUserIdAndStatus(toUserId, HandoffStatus.SUBMITTED, pageable);
    }

    @Override
    public List<ClinicalHandoff> getPatientHandoffs(String patientId) {
        return handoffRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }
}

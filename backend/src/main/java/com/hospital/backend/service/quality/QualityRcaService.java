package com.hospital.backend.service.quality;

import com.hospital.backend.model.quality.QualityRootCauseAnalysis;
import com.hospital.backend.repository.quality.QualityRootCauseAnalysisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QualityRcaService {

    private final QualityRootCauseAnalysisRepository repository;

    public QualityRootCauseAnalysis approveRca(String rcaId, String approverId) {
        QualityRootCauseAnalysis rca = repository.findById(rcaId)
                .orElseThrow(() -> new IllegalArgumentException("RCA not found"));
        if ("APPROVED".equals(rca.getStatus())) {
            throw new IllegalStateException("Approved RCA version is immutable");
        }
        rca.setStatus("APPROVED");
        rca.setApprovedByStaffId(approverId);
        return repository.save(rca);
    }
}

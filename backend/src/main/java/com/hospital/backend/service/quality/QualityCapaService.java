package com.hospital.backend.service.quality;

import com.hospital.backend.model.quality.QualityCapaAction;
import com.hospital.backend.repository.quality.QualityCapaActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QualityCapaService {

    private final QualityCapaActionRepository repository;

    public QualityCapaAction closeCapa(String capaId) {
        QualityCapaAction capa = repository.findById(capaId)
                .orElseThrow(() -> new IllegalArgumentException("CAPA not found"));
        if (capa.getCompletionEvidenceRef() == null || capa.getCompletionEvidenceRef().isBlank()) {
            throw new IllegalStateException("CAPA cannot close without completion evidence");
        }
        if (!capa.isEffectivenessVerified()) {
            throw new IllegalStateException("CAPA cannot close without effectiveness verification");
        }
        capa.setStatus("CLOSED");
        return repository.save(capa);
    }
}

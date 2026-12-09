package com.hospital.backend.service.quality;

import com.hospital.backend.model.quality.QualityAuditTemplate;
import com.hospital.backend.repository.quality.QualityAuditTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QualityAuditTemplateService {

    private final QualityAuditTemplateRepository repository;

    public QualityAuditTemplate updateTemplate(QualityAuditTemplate template) {
        if (template.isLockedByCompletedAudits()) {
            throw new IllegalStateException("Cannot modify historical template used by completed audits");
        }
        return repository.save(template);
    }
}

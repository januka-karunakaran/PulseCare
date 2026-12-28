package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lab.CreateLabTestRequest;
import com.hospital.backend.dto.lab.UpdateLabTestRequest;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.exception.ResourceNotFoundException;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabTestCatalogHistory;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.repository.lis.LabTestCatalogHistoryRepository;
import com.hospital.backend.security.AuthorizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LisCatalogService {

    private final LabTestDefinitionRepository testDefinitionRepository;
    private final LabTestCatalogHistoryRepository historyRepository;
    private final AuthorizationService authz;

    public LabTestDefinition createTest(CreateLabTestRequest request) {
        String normalizedCode = request.getTestCode().trim().toUpperCase();
        if (testDefinitionRepository.existsByTestCode(normalizedCode)) {
            throw new BadRequestException("A laboratory test with code '" + normalizedCode + "' already exists");
        }
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        LabTestDefinition saved = testDefinitionRepository.save(LabTestDefinition.builder()
                .testCode(normalizedCode)
                .testName(request.getTestName().trim())
                .category(request.getCategory().trim())
                .description(request.getDescription())
                .specimenType(request.getSpecimenType().trim())
                .sampleVolume(request.getSampleVolume())
                .collectionInstructions(request.getCollectionInstructions())
                .defaultUnit(request.getDefaultUnit())
                .referenceRangeMetadata(request.getReferenceRangeMetadata())
                .department(request.getDepartment() != null ? request.getDepartment() : LisDepartment.GENERAL)
                .resultType(request.getResultType() != null ? request.getResultType() : "NUMERIC")
                .loincCode(request.getLoincCode())
                .expectedTurnaroundMinutes(request.getExpectedTurnaroundMinutes())
                .requiresQc(Boolean.TRUE.equals(request.getRequiresQc()))
                .criticalRuleRequired(Boolean.TRUE.equals(request.getCriticalRuleRequired()))
                .updatedByUserId(actor.getId())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build());
        recordHistory(saved, "CREATED", actor.getId(), now);
        return saved;
    }

    public LabTestDefinition updateTest(String testId, UpdateLabTestRequest request) {
        LabTestDefinition def = testDefinitionRepository.findById(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory test definition not found: " + testId));
        User actor = authz.getCurrentUser();
        if (request.getTestName() != null) def.setTestName(request.getTestName().trim());
        if (request.getCategory() != null) def.setCategory(request.getCategory().trim());
        if (request.getDescription() != null) def.setDescription(request.getDescription());
        if (request.getSpecimenType() != null) def.setSpecimenType(request.getSpecimenType().trim());
        if (request.getSampleVolume() != null) def.setSampleVolume(request.getSampleVolume());
        if (request.getCollectionInstructions() != null) def.setCollectionInstructions(request.getCollectionInstructions());
        if (request.getDefaultUnit() != null) def.setDefaultUnit(request.getDefaultUnit());
        if (request.getReferenceRangeMetadata() != null) def.setReferenceRangeMetadata(request.getReferenceRangeMetadata());
        if (request.getDepartment() != null) def.setDepartment(request.getDepartment());
        if (request.getResultType() != null) def.setResultType(request.getResultType());
        if (request.getLoincCode() != null) def.setLoincCode(request.getLoincCode());
        if (request.getExpectedTurnaroundMinutes() != null) def.setExpectedTurnaroundMinutes(request.getExpectedTurnaroundMinutes());
        if (request.getRequiresQc() != null) def.setRequiresQc(request.getRequiresQc());
        if (request.getCriticalRuleRequired() != null) def.setCriticalRuleRequired(request.getCriticalRuleRequired());
        if (request.getActive() != null) def.setActive(request.getActive());
        Instant now = Instant.now();
        def.setUpdatedByUserId(actor.getId());
        def.setUpdatedAt(now);
        LabTestDefinition saved = testDefinitionRepository.save(def);
        recordHistory(saved, "UPDATED", actor.getId(), now);
        return saved;
    }

    public LabTestDefinition setTestActive(String testId, boolean active) {
        LabTestDefinition def = testDefinitionRepository.findById(testId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory test definition not found: " + testId));
        User actor = authz.getCurrentUser();
        Instant now = Instant.now();
        def.setActive(active);
        def.setUpdatedByUserId(actor.getId());
        def.setUpdatedAt(now);
        LabTestDefinition saved = testDefinitionRepository.save(def);
        recordHistory(saved, active ? "ACTIVATED" : "DEACTIVATED", actor.getId(), now);
        return saved;
    }

    public List<LabTestDefinition> getByDepartment(LisDepartment department) {
        return testDefinitionRepository.findByDepartmentAndActiveTrue(department);
    }

    public List<LabTestCatalogHistory> getCatalogHistory(String testId) {
        return historyRepository.findByTestDefinitionIdOrderByChangedAtDesc(testId);
    }

    private void recordHistory(LabTestDefinition def, String action, String userId, Instant at) {
        historyRepository.save(LabTestCatalogHistory.builder()
                .testDefinitionId(def.getId())
                .testCode(def.getTestCode())
                .action(action)
                .testName(def.getTestName())
                .department(def.getDepartment())
                .specimenType(def.getSpecimenType())
                .defaultUnit(def.getDefaultUnit())
                .active(def.isActive())
                .changedByUserId(userId)
                .changedAt(at)
                .build());
    }
}

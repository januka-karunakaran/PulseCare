package com.hospital.backend.service.supplychain;

import com.hospital.backend.model.supplychain.DepartmentStockIssue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConsumableIntegrationService {

    private final DepartmentStockIssueService issueService;

    @Data
    @AllArgsConstructor
    public static class DepartmentUsageSummary {
        private String department;
        private int totalIssueDocuments;
        private Map<String, BigDecimal> quantityBySku;
        private String hardwareAnalyzerIntegrationStatus;
    }

    public DepartmentStockIssue issueLaboratoryConsumables(
            String facilityId,
            String labLocationId,
            List<DepartmentStockIssue.IssueLine> items,
            String actorUserId,
            String actorRole) {
        DepartmentStockIssue req = DepartmentStockIssue.builder()
                .requestingDepartment("LABORATORY")
                .issuingLocationId(labLocationId)
                .items(items)
                .build();
        return issueService.issueToDepartment(facilityId, req, actorUserId, actorRole);
    }

    public DepartmentUsageSummary getDepartmentUsageSummary(String facilityId, String department) {
        String dept = (department == null || department.isBlank()) ? "LABORATORY" : department.trim().toUpperCase();
        List<DepartmentStockIssue> issues = issueService.list(facilityId, dept);
        Map<String, BigDecimal> bySku = new LinkedHashMap<>();
        for (DepartmentStockIssue issue : issues) {
            if (issue.getItems() == null) continue;
            for (DepartmentStockIssue.IssueLine line : issue.getItems()) {
                String key = line.getSku() != null ? line.getSku() : line.getItemId();
                bySku.merge(key, line.getQuantity() != null ? line.getQuantity() : BigDecimal.ZERO, BigDecimal::add);
            }
        }
        return new DepartmentUsageSummary(dept, issues.size(), bySku, "NOT_CONFIGURED");
    }
}

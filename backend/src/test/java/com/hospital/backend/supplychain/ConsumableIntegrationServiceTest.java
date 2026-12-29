package com.hospital.backend.supplychain;

import com.hospital.backend.model.supplychain.DepartmentStockIssue;
import com.hospital.backend.service.supplychain.ConsumableIntegrationService;
import com.hospital.backend.service.supplychain.DepartmentStockIssueService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsumableIntegrationServiceTest {

    @Mock
    private DepartmentStockIssueService issueService;

    @InjectMocks
    private ConsumableIntegrationService service;

    @Test
    void aggregatesDepartmentConsumableUsageWithHonestHardwareStatus() {
        DepartmentStockIssue i1 = DepartmentStockIssue.builder()
                .requestingDepartment("LABORATORY")
                .items(List.of(DepartmentStockIssue.IssueLine.builder().sku("LAB-TUBE-01").quantity(new BigDecimal("25")).build()))
                .build();
        DepartmentStockIssue i2 = DepartmentStockIssue.builder()
                .requestingDepartment("LABORATORY")
                .items(List.of(DepartmentStockIssue.IssueLine.builder().sku("LAB-TUBE-01").quantity(new BigDecimal("15")).build()))
                .build();

        when(issueService.list("FAC-1", "LABORATORY")).thenReturn(List.of(i1, i2));

        var summary = service.getDepartmentUsageSummary("FAC-1", "LABORATORY");
        assertEquals(2, summary.getTotalIssueDocuments());
        assertEquals(new BigDecimal("40"), summary.getQuantityBySku().get("LAB-TUBE-01"));
        assertEquals("NOT_CONFIGURED", summary.getHardwareAnalyzerIntegrationStatus());
    }
}

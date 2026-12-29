package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.DepartmentStockIssue;
import com.hospital.backend.repository.supplychain.DepartmentStockIssueRepository;
import com.hospital.backend.service.supplychain.DepartmentStockIssueService;
import com.hospital.backend.service.supplychain.StockLedgerService;
import com.hospital.backend.service.supplychain.StockLocationService;
import com.hospital.backend.service.supplychain.SupplyChainBatchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentStockIssueServiceTest {

    @Mock
    private DepartmentStockIssueRepository issueRepository;
    @Mock
    private StockLocationService locationService;
    @Mock
    private SupplyChainBatchService batchService;
    @Mock
    private StockLedgerService ledgerService;

    @InjectMocks
    private DepartmentStockIssueService service;

    @Test
    void validatesLocationAccessAndRecordsIssueLedger() {
        DepartmentStockIssue req = DepartmentStockIssue.builder()
                .requestingDepartment("ICU")
                .issuingLocationId("loc-central")
                .items(List.of(DepartmentStockIssue.IssueLine.builder()
                        .itemId("item-1").sku("SURG-01").batchId("b-1").quantity(new BigDecimal("4")).build()))
                .build();
        when(issueRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DepartmentStockIssue saved = service.issueToDepartment("FAC-1", req, "wh-1", "ADMIN");
        assertEquals("ISSUED", saved.getStatus());
        assertEquals("ICU", saved.getRequestingDepartment());
        verify(locationService).assertLocationAccess("FAC-1", "loc-central", "ADMIN");
        verify(batchService).consumeFromBatch("FAC-1", "b-1", new BigDecimal("4"));
        verify(ledgerService).recordMovement(eq("FAC-1"), eq("item-1"), eq("SURG-01"), eq("loc-central"),
                eq("b-1"), eq(SupplyChainMovementType.ISSUE), eq(new BigDecimal("4")),
                any(), eq("DEPARTMENT_ISSUE"), any(), any(), eq("wh-1"), eq("ADMIN"), any());
    }
}

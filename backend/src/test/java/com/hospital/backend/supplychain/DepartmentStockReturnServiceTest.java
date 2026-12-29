package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.ReturnCondition;
import com.hospital.backend.enums.supplychain.ReturnDisposition;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.DepartmentStockReturn;
import com.hospital.backend.repository.supplychain.DepartmentStockReturnRepository;
import com.hospital.backend.service.supplychain.DepartmentStockReturnService;
import com.hospital.backend.service.supplychain.StockLedgerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentStockReturnServiceTest {

    @Mock
    private DepartmentStockReturnRepository returnRepository;
    @Mock
    private StockLedgerService ledgerService;

    @InjectMocks
    private DepartmentStockReturnService service;

    @Test
    void blocksRestockingContaminatedReturnsAndQuarantinesSafely() {
        DepartmentStockReturn contaminated = DepartmentStockReturn.builder()
                .id("ret-1").facilityId("FAC-1").originalIssueId("ISS-1")
                .returnLocationId("loc-central").itemId("item-1").sku("SKU-1")
                .returnedQuantity(new BigDecimal("2")).condition(ReturnCondition.CONTAMINATED)
                .disposition(ReturnDisposition.PENDING_INSPECTION).build();

        when(returnRepository.findById("ret-1")).thenReturn(Optional.of(contaminated));
        when(returnRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(IllegalStateException.class, () ->
                service.inspectReturn("FAC-1", "ret-1", ReturnDisposition.RESTOCKED, "bad", "qa-1", "ADMIN"));

        DepartmentStockReturn quarantined = service.inspectReturn(
                "FAC-1", "ret-1", ReturnDisposition.QUARANTINED, "Contaminated seal broken", "qa-1", "ADMIN");
        assertEquals(ReturnDisposition.QUARANTINED, quarantined.getDisposition());
        verify(ledgerService).recordMovement(eq("FAC-1"), eq("item-1"), eq("SKU-1"), eq("loc-central"),
                isNull(), eq(SupplyChainMovementType.QUARANTINE), eq(new BigDecimal("2")),
                any(), any(), any(), any(), any(), any(), any());
    }
}

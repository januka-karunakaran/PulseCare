package com.hospital.backend.supplychain;

import com.hospital.backend.enums.RequisitionStatus;
import com.hospital.backend.model.supplychain.SupplyChainRequisition;
import com.hospital.backend.repository.supplychain.SupplyChainRequisitionRepository;
import com.hospital.backend.service.supplychain.SupplyChainRequisitionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplyChainRequisitionServiceTest {

    @Mock
    private SupplyChainRequisitionRepository requisitionRepository;

    @InjectMocks
    private SupplyChainRequisitionService service;

    @Test
    void createsDraftWithTotalCostAndSubmitsCleanly() {
        SupplyChainRequisition req = SupplyChainRequisition.builder()
                .requestingDepartment("LABORATORY")
                .businessJustification("Monthly reagent replenishment")
                .items(List.of(SupplyChainRequisition.RequisitionLineItem.builder()
                        .itemId("item-1").sku("LAB-001").requestedQuantity(new BigDecimal("10"))
                        .estimatedUnitCostLkr(new BigDecimal("250.00")).build()))
                .build();

        when(requisitionRepository.save(any())).thenAnswer(inv -> {
            SupplyChainRequisition r = inv.getArgument(0);
            if (r.getId() == null) r.setId("req-1");
            return r;
        });

        SupplyChainRequisition draft = service.createRequisition("FAC-1", req, "tech-1", "Lab Tech");
        assertEquals(RequisitionStatus.DRAFT, draft.getStatus());
        assertEquals(new BigDecimal("2500.00"), draft.getTotalEstimatedCostLkr());

        when(requisitionRepository.findById("req-1")).thenReturn(Optional.of(draft));
        SupplyChainRequisition submitted = service.submitRequisition("FAC-1", "req-1", "tech-1", "LAB_TECH");
        assertEquals(RequisitionStatus.SUBMITTED, submitted.getStatus());
        assertEquals(1, submitted.getApprovalHistory().size());

        assertThrows(SecurityException.class, () ->
                service.approveRequisition("FAC-1", "req-1", "tech-1", "ADMIN", "self approve"));

        SupplyChainRequisition approved = service.approveRequisition("FAC-1", "req-1", "admin-2", "ADMIN", "Verified");
        assertEquals(RequisitionStatus.APPROVED, approved.getStatus());
        assertEquals(2, approved.getApprovalHistory().size());
    }
}

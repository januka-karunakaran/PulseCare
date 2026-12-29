package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.InventoryClassification;
import com.hospital.backend.enums.supplychain.InventoryItemStatus;
import com.hospital.backend.model.supplychain.SupplyChainItem;
import com.hospital.backend.repository.supplychain.SupplyChainItemRepository;
import com.hospital.backend.service.supplychain.SupplyChainCatalogueService;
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
class SupplyChainCatalogueServiceTest {

    @Mock
    private SupplyChainItemRepository itemRepository;

    @InjectMocks
    private SupplyChainCatalogueService catalogueService;

    @Test
    void createsNonMedicineConsumableItemAndRejectsDuplicateSku() {
        SupplyChainItem req = SupplyChainItem.builder()
                .sku("lab-tube-001")
                .name("EDTA Blood Collection Tube")
                .classification(InventoryClassification.LAB_CONSUMABLE)
                .baseUnitCode("box")
                .standardUnitCostLkr(new BigDecimal("1450.00"))
                .build();

        when(itemRepository.findByFacilityIdAndSku("FAC-1", "LAB-TUBE-001")).thenReturn(Optional.empty());
        when(itemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupplyChainItem saved = catalogueService.createItem("FAC-1", req);
        assertEquals("LAB-TUBE-001", saved.getSku());
        assertEquals("BOX", saved.getBaseUnitCode());
        assertEquals(InventoryClassification.LAB_CONSUMABLE, saved.getClassification());
        assertEquals(InventoryItemStatus.ACTIVE, saved.getStatus());

        when(itemRepository.findByFacilityIdAndSku("FAC-1", "LAB-TUBE-001")).thenReturn(Optional.of(saved));
        assertThrows(IllegalStateException.class, () -> catalogueService.createItem("FAC-1", req));
    }

    @Test
    void filtersItemsByStatusAndQueryWithinFacility() {
        SupplyChainItem active = SupplyChainItem.builder()
                .id("1").facilityId("FAC-1").sku("SURG-GLV-M")
                .name("Sterile Gloves Medium").classification(InventoryClassification.SURGICAL_SUPPLY)
                .status(InventoryItemStatus.ACTIVE).build();
        SupplyChainItem inactive = SupplyChainItem.builder()
                .id("2").facilityId("FAC-1").sku("GEN-MOP-01")
                .name("Ward Mop").classification(InventoryClassification.GENERAL_SUPPLY)
                .status(InventoryItemStatus.INACTIVE).build();

        when(itemRepository.findByFacilityIdOrderByNameAsc("FAC-1")).thenReturn(List.of(active, inactive));

        List<SupplyChainItem> result = catalogueService.listItems("FAC-1", null, InventoryItemStatus.ACTIVE, "gloves");
        assertEquals(1, result.size());
        assertEquals("SURG-GLV-M", result.get(0).getSku());
    }
}

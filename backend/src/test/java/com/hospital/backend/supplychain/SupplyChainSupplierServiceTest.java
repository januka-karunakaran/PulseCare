package com.hospital.backend.supplychain;

import com.hospital.backend.enums.SupplierStatus;
import com.hospital.backend.model.supplychain.SupplyChainSupplier;
import com.hospital.backend.repository.supplychain.SupplyChainSupplierRepository;
import com.hospital.backend.service.supplychain.SupplyChainSupplierService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplyChainSupplierServiceTest {

    @Mock
    private SupplyChainSupplierRepository supplierRepository;

    @InjectMocks
    private SupplyChainSupplierService supplierService;

    @Test
    void createsSupplierWithNormalizedCodeAndPreventsDuplicates() {
        SupplyChainSupplier req = SupplyChainSupplier.builder()
                .supplierCode("sup-med-01").name("Lanka Med Supplies Ltd")
                .supportedCategories(List.of("LAB_CONSUMABLE", "SURGICAL_SUPPLY")).build();

        when(supplierRepository.findByFacilityIdAndSupplierCode("FAC-1", "SUP-MED-01")).thenReturn(Optional.empty());
        when(supplierRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SupplyChainSupplier created = supplierService.createSupplier("FAC-1", req);
        assertEquals("SUP-MED-01", created.getSupplierCode());
        assertEquals(SupplierStatus.APPROVED, created.getStatus());

        when(supplierRepository.findByFacilityIdAndSupplierCode("FAC-1", "SUP-MED-01")).thenReturn(Optional.of(created));
        assertThrows(IllegalStateException.class, () -> supplierService.createSupplier("FAC-1", req));
    }
}

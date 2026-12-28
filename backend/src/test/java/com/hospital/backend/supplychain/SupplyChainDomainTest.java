package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.StockStatus;
import com.hospital.backend.model.supplychain.StockBalance;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SupplyChainDomainTest {

    @Test
    void recalculateDerivedFieldsComputesAvailableAndStatusAccurately() {
        StockBalance balance = StockBalance.builder()
                .itemId("item-1")
                .locationId("loc-central")
                .onHandQuantity(new BigDecimal("100"))
                .reservedQuantity(new BigDecimal("20"))
                .quarantinedQuantity(new BigDecimal("10"))
                .reorderLevel(new BigDecimal("25"))
                .build();

        balance.recalculateDerivedFields();
        assertEquals(new BigDecimal("70"), balance.getAvailableQuantity());
        assertEquals(StockStatus.IN_STOCK, balance.getStockStatus());

        balance.setReservedQuantity(new BigDecimal("70"));
        balance.recalculateDerivedFields();
        assertEquals(new BigDecimal("20"), balance.getAvailableQuantity());
        assertEquals(StockStatus.LOW_STOCK, balance.getStockStatus());

        balance.setReservedQuantity(new BigDecimal("0"));
        balance.setQuarantinedQuantity(new BigDecimal("100"));
        balance.recalculateDerivedFields();
        assertEquals(BigDecimal.ZERO, balance.getAvailableQuantity());
        assertEquals(StockStatus.QUARANTINED, balance.getStockStatus());
    }
}

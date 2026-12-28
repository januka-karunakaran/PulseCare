package com.hospital.backend.supplychain;

import com.hospital.backend.enums.supplychain.ReservationStatus;
import com.hospital.backend.enums.supplychain.SupplyChainMovementType;
import com.hospital.backend.model.supplychain.StockReservation;
import com.hospital.backend.repository.supplychain.StockReservationRepository;
import com.hospital.backend.service.supplychain.StockLedgerService;
import com.hospital.backend.service.supplychain.StockReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockReservationServiceTest {

    @Mock
    private StockReservationRepository reservationRepository;
    @Mock
    private StockLedgerService ledgerService;

    @InjectMocks
    private StockReservationService reservationService;

    @Test
    void preventsDuplicateReservationsAndExpiresStaleOnes() {
        StockReservation existing = StockReservation.builder()
                .id("res-1").facilityId("FAC-1").idempotencyKey("KEY-1")
                .status(ReservationStatus.ACTIVE).quantity(new BigDecimal("5")).build();
        when(reservationRepository.findByFacilityIdAndIdempotencyKey("FAC-1", "KEY-1"))
                .thenReturn(Optional.of(existing));

        StockReservation dup = reservationService.reserveStock(
                "FAC-1", "item-1", "SKU-1", "loc-1", null, new BigDecimal("5"),
                "ORDER", "ord-1", "KEY-1", "u1", "ADMIN", 30);
        assertEquals("res-1", dup.getId());
        verifyNoInteractions(ledgerService);

        StockReservation stale = StockReservation.builder()
                .id("res-stale").facilityId("FAC-1").itemId("item-1").sku("SKU-1")
                .locationId("loc-1").quantity(new BigDecimal("3"))
                .status(ReservationStatus.ACTIVE).expiresAt(Instant.now().minusSeconds(60)).build();
        when(reservationRepository.findByFacilityIdAndStatusAndExpiresAtBefore(eq("FAC-1"), eq(ReservationStatus.ACTIVE), any()))
                .thenReturn(List.of(stale));
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        int expired = reservationService.expireStaleReservations("FAC-1", Instant.now());
        assertEquals(1, expired);
        assertEquals(ReservationStatus.EXPIRED, stale.getStatus());
        verify(ledgerService).recordMovement(
                eq("FAC-1"), eq("item-1"), eq("SKU-1"), eq("loc-1"), isNull(),
                eq(SupplyChainMovementType.RESERVATION_RELEASE), eq(new BigDecimal("3")),
                eq(BigDecimal.ZERO), any(), any(), eq("EXP-res-stale"), eq("SYSTEM"), eq("SYSTEM"), eq("RESERVATION_EXPIRED"));
    }
}

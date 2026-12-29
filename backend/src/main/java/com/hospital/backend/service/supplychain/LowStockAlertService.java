package com.hospital.backend.service.supplychain;

import com.hospital.backend.model.supplychain.LowStockAlert;
import com.hospital.backend.model.supplychain.StockBalance;
import com.hospital.backend.repository.supplychain.LowStockAlertRepository;
import com.hospital.backend.repository.supplychain.StockBalanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LowStockAlertService {

    private final LowStockAlertRepository alertRepository;
    private final StockBalanceRepository balanceRepository;

    public List<LowStockAlert> evaluateAndGenerateAlerts(String facilityId) {
        String tenant = normalizeFacility(facilityId);
        List<StockBalance> balances = balanceRepository.findByFacilityId(tenant);
        List<LowStockAlert> created = new ArrayList<>();

        for (StockBalance bal : balances) {
            if (bal.getReorderLevel() == null || bal.getAvailableQuantity() == null) continue;
            boolean isLow = bal.getAvailableQuantity().compareTo(bal.getReorderLevel()) <= 0;
            var existingOpt = alertRepository.findByFacilityIdAndItemIdAndLocationIdAndAlertStatusIn(
                    tenant, bal.getItemId(), bal.getLocationId(), List.of("OPEN", "ACKNOWLEDGED"));

            if (isLow && existingOpt.isEmpty()) {
                created.add(alertRepository.save(LowStockAlert.builder()
                        .facilityId(tenant)
                        .itemId(bal.getItemId())
                        .sku(bal.getSku())
                        .locationId(bal.getLocationId())
                        .availableQuantity(bal.getAvailableQuantity())
                        .reorderLevel(bal.getReorderLevel())
                        .alertStatus("OPEN")
                        .createdAt(Instant.now())
                        .build()));
            } else if (!isLow && existingOpt.isPresent()) {
                LowStockAlert existing = existingOpt.get();
                existing.setAlertStatus("RESOLVED");
                existing.setResolvedAt(Instant.now());
                alertRepository.save(existing);
            }
        }
        return created;
    }

    public LowStockAlert acknowledgeAlert(String facilityId, String id, String actorUserId) {
        String tenant = normalizeFacility(facilityId);
        LowStockAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + id));
        if (!tenant.equals(alert.getFacilityId())) {
            throw new IllegalStateException("Cross-facility alert access denied");
        }
        if (!"OPEN".equals(alert.getAlertStatus())) {
            throw new IllegalStateException("Only OPEN alerts can be acknowledged");
        }
        alert.setAlertStatus("ACKNOWLEDGED");
        alert.setAcknowledgedByUserId(actorUserId);
        alert.setAcknowledgedAt(Instant.now());
        return alertRepository.save(alert);
    }

    public List<LowStockAlert> list(String facilityId, String status) {
        String tenant = normalizeFacility(facilityId);
        return (status != null && !status.isBlank())
                ? alertRepository.findByFacilityIdAndAlertStatusOrderByCreatedAtDesc(tenant, status.trim().toUpperCase())
                : alertRepository.findByFacilityIdOrderByCreatedAtDesc(tenant);
    }

    private String normalizeFacility(String facilityId) {
        return (facilityId == null || facilityId.isBlank()) ? "DEFAULT" : facilityId.trim();
    }
}

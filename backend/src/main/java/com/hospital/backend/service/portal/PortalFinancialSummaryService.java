package com.hospital.backend.service.portal;

import java.math.BigDecimal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalFinancialSummaryService {

    private final PatientPortalLinkingService linkingService;

    public Map<String, Object> buildFinancialSummary(
            String principalId,
            String patientId,
            String facilityId,
            BigDecimal totalInvoicedLkr,
            BigDecimal totalPaidLkr) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        BigDecimal invoiced = totalInvoicedLkr == null ? BigDecimal.ZERO : totalInvoicedLkr;
        BigDecimal paid = totalPaidLkr == null ? BigDecimal.ZERO : totalPaidLkr;
        BigDecimal balance = invoiced.subtract(paid).max(BigDecimal.ZERO);
        return Map.of(
                "patientId", patientId,
                "currency", "LKR",
                "totalInvoiced", invoiced,
                "totalPaid", paid,
                "outstandingBalance", balance,
                "paymentGatewayStatus", "NOT_CONFIGURED"
        );
    }
}

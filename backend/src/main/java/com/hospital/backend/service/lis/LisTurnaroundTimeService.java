package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lis.LabTurnaroundSummaryDto;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.model.LabOrder;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.LabSpecimen;
import com.hospital.backend.repository.LabOrderRepository;
import com.hospital.backend.repository.LabResultRepository;
import com.hospital.backend.repository.LabSpecimenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LisTurnaroundTimeService {

    private final LabOrderRepository orderRepository;
    private final LabSpecimenRepository specimenRepository;
    private final LabResultRepository resultRepository;

    public LabTurnaroundSummaryDto calculateSummary(LisDepartment department, Instant from, Instant to) {
        List<LabOrder> orders = orderRepository.findAll().stream()
                .filter(o -> department == null || department == o.getPrimaryDepartment())
                .filter(o -> from == null || (o.getOrderedAt() != null && !o.getOrderedAt().isBefore(from)))
                .filter(o -> to == null || (o.getOrderedAt() != null && !o.getOrderedAt().isAfter(to)))
                .toList();

        List<LabTurnaroundSummaryDto.OrderTatEntry> entries = new ArrayList<>();
        int complete = 0;
        int incomplete = 0;
        long totalSum = 0;

        for (LabOrder order : orders) {
            List<LabSpecimen> specimens = specimenRepository.findByLabOrderId(order.getId());
            List<LabResult> results = resultRepository.findByLabOrderId(order.getId());

            Instant orderedAt = order.getOrderedAt();
            Instant collectedAt = specimens.stream().map(LabSpecimen::getCollectedAt).filter(Objects::nonNull).min(Instant::compareTo).orElse(null);
            Instant accessionedAt = specimens.stream().map(LabSpecimen::getAccessionedAt).filter(Objects::nonNull).min(Instant::compareTo).orElse(null);
            Instant releasedAt = results.stream().map(LabResult::getReleasedAt).filter(Objects::nonNull).max(Instant::compareTo).orElse(null);

            Long orderToCollect = diffMinutes(orderedAt, collectedAt);
            Long collectToAccession = diffMinutes(collectedAt, accessionedAt);
            Long accessionToRelease = diffMinutes(accessionedAt, releasedAt);
            Long totalTat = diffMinutes(orderedAt, releasedAt);

            boolean isComplete = orderedAt != null && collectedAt != null && accessionedAt != null && releasedAt != null;
            if (isComplete) {
                complete++;
                totalSum += totalTat;
            } else {
                incomplete++;
            }

            entries.add(LabTurnaroundSummaryDto.OrderTatEntry.builder()
                    .labOrderId(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .orderToCollectMinutes(orderToCollect)
                    .collectToAccessionMinutes(collectToAccession)
                    .accessionToReleaseMinutes(accessionToRelease)
                    .totalOrderToReleaseMinutes(totalTat)
                    .dataCompleteness(isComplete ? "COMPLETE" : "INCOMPLETE_TIMESTAMPS")
                    .build());
        }

        return LabTurnaroundSummaryDto.builder()
                .department(department)
                .totalOrdersEvaluated(orders.size())
                .ordersWithCompleteTimestamps(complete)
                .ordersWithMissingTimestamps(incomplete)
                .averageTotalTatMinutes(complete > 0 ? (double) totalSum / complete : null)
                .entries(entries)
                .build();
    }

    private Long diffMinutes(Instant start, Instant end) {
        if (start == null || end == null) {
            return null;
        }
        return Math.max(0L, Duration.between(start, end).toMinutes());
    }
}
